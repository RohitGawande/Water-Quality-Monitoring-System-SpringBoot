package com.wqms.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.wqms.model.Complaint;
import com.wqms.model.User;
import com.wqms.model.Admin;
import com.wqms.util.PasswordHasher;
import com.wqms.repository.AdminRepository;
import com.wqms.repository.ComplaintRepository;
import com.wqms.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PortalServiceTest {
    private UserRepository users;
    private ComplaintRepository complaints;
    private AdminRepository admins;
    private PortalService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        complaints = mock(ComplaintRepository.class);
        admins = mock(AdminRepository.class);
        service = new PortalService(users, complaints, admins);
    }

    @Test
    void statusUpdateChangesComplaintAndSavesIt() {
        Complaint complaint = new Complaint();
        complaint.setComplaintId(7);
        when(complaints.findById(7)).thenReturn(Optional.of(complaint));

        assertTrue(service.updateStatus(7, "Resolved", "Water tested and cleared"));

        assertEquals("Resolved", complaint.getStatus());
        assertEquals("Water tested and cleared", complaint.getAdminRemarks());
        verify(complaints).save(complaint);
    }

    @Test
    void statusUpdateReturnsFalseForUnknownComplaint() {
        when(complaints.findById(404)).thenReturn(Optional.empty());

        assertFalse(service.updateStatus(404, "Resolved", "No record"));

        verify(complaints, never()).save(any());
    }

    @Test
    void invalidStatusDoesNotWrite() {
        assertFalse(service.updateStatus(7, "Arbitrary", ""));
        verifyNoInteractions(complaints);
    }

    @Test
    void registrationHashesPasswordAndNormalizesEmail() {
        User user = new User("Demo", "Demo@Example.com", "9000000001", "Password@123", null, null, null, null);
        when(users.save(user)).thenReturn(user);
        service.register(user);
        assertEquals("demo@example.com", user.getEmail());
        assertTrue(user.isActive());
        assertNotEquals("Password@123", user.getPassword());
        assertTrue(service.matchesPassword("Password@123", user.getPassword()));
    }

    @Test
    void loginRejectsWrongPasswordAndAcceptsCorrectPassword() {
        User user = new User();
        user.setPassword(PasswordHasher.hash("Password@123"));
        when(users.findByEmailAndActiveTrue("demo@example.com")).thenReturn(Optional.of(user));
        assertTrue(service.loginUser("demo@example.com", "wrong").isEmpty());
        assertTrue(service.loginUser("DEMO@example.com", "Password@123").isPresent());
    }

    @Test
    void changePasswordRequiresCurrentPassword() {
        User user = new User();
        user.setPassword(PasswordHasher.hash("Password@123"));
        when(users.findById(7)).thenReturn(Optional.of(user));
        assertFalse(service.changePassword(7, "wrong", "NewPassword@123"));
        verify(users, never()).save(any());
        assertTrue(service.changePassword(7, "Password@123", "NewPassword@123"));
        assertTrue(service.matchesPassword("NewPassword@123", user.getPassword()));
    }
    @Test
    void adminLoginUsesHashedPassword() {
        Admin admin = new Admin();
        admin.setPassword(PasswordHasher.hash("Admin@123"));
        when(admins.findByEmailAndActiveTrue("admin@wqms.example")).thenReturn(Optional.of(admin));
        assertTrue(service.loginAdmin("ADMIN@wqms.example", "Admin@123").isPresent());
        assertTrue(service.loginAdmin("admin@wqms.example", "wrong").isEmpty());
    }
}
