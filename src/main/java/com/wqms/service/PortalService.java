package com.wqms.service;

import com.wqms.model.Admin;
import com.wqms.util.PasswordHasher;
import com.wqms.model.Complaint;
import com.wqms.model.User;
import com.wqms.model.ComplaintStatus;
import java.util.Locale;
import com.wqms.repository.AdminRepository;
import com.wqms.repository.ComplaintRepository;
import com.wqms.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PortalService {
    private final UserRepository users;
    private final ComplaintRepository complaints;
    private final AdminRepository admins;

    public PortalService(UserRepository users, ComplaintRepository complaints, AdminRepository admins) {
        this.users = users;
        this.complaints = complaints;
        this.admins = admins;
    }

    public Optional<User> loginUser(String email, String password) {
        return users.findByEmailAndActiveTrue(normalizeEmail(email))
                .filter(user -> matchesPassword(password, user.getPassword()));
    }

    public Optional<Admin> loginAdmin(String email, String password) {
        return admins.findByEmailAndActiveTrue(normalizeEmail(email))
                .filter(admin -> matchesPassword(password, admin.getPassword()));
    }

    public boolean emailExists(String email) {
        return users.existsByEmail(normalizeEmail(email));
    }

    @Transactional
    public User register(User user) {
        user.setEmail(normalizeEmail(user.getEmail()));
        if (!validPassword(user.getPassword())) throw new IllegalArgumentException("Password must be 8–72 characters.");
        user.setPassword(PasswordHasher.hash(user.getPassword()));
        user.setActive(true);
        return users.save(user);
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean validPassword(String password) {
        return password != null && password.length() >= 8 && password.length() <= 72;
    }

    public boolean matchesPassword(String entered, String stored) {
        return PasswordHasher.matches(entered, stored);
    }

    @Transactional
    public boolean changePassword(int id, String current, String next) {
        if (!validPassword(next)) return false;
        return users.findById(id).filter(user -> matchesPassword(current, user.getPassword())).map(user -> {
            user.setPassword(PasswordHasher.hash(next));
            users.save(user);
            return true;
        }).orElse(false);
    }

    @Transactional
    public User saveUser(User user) {
        return users.save(user);
    }

    public Optional<User> user(int id) {
        return users.findById(id);
    }

    public List<User> allUsers() {
        return users.findAll();
    }

    public List<Complaint> userComplaints(int userId) {
        return complaints.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Complaint> allComplaints() {
        List<Complaint> rows = complaints.findAllByOrderByCreatedAtDesc();
        var ids = rows.stream().map(Complaint::getUserId).distinct().toList();
        var reporters = new java.util.HashMap<Integer, User>();
        users.findAllById(ids).forEach(user -> reporters.put(user.getUserId(), user));
        rows.forEach(row -> {
            User reporter = reporters.get(row.getUserId());
            if (reporter != null) setReporter(row, reporter);
        });
        return rows;
    }

    public Optional<Complaint> complaint(int id) {
        return complaints.findById(id).map(this::addReporter);
    }

    private Complaint addReporter(Complaint complaint) {
        users.findById(complaint.getUserId()).ifPresent(user -> setReporter(complaint, user));
        return complaint;
    }

    private void setReporter(Complaint complaint, User user) {
        complaint.setUserName(user.getFullName());
        complaint.setUserEmail(user.getEmail());
        complaint.setUserMobile(user.getMobile());
    }

    @Transactional
    public Complaint saveComplaint(Complaint complaint) {
        return complaints.save(complaint);
    }

    @Transactional
    public boolean updateStatus(int id, String status, String remarks) {
        if (!ComplaintStatus.isValid(status) || (remarks != null && remarks.length() > 2000)) return false;
        Optional<Complaint> result = complaints.findById(id);
        if (result.isEmpty()) return false;
        Complaint complaint = result.get();
        complaint.setStatus(status);
        complaint.setAdminRemarks(remarks);
        complaints.save(complaint);
        return true;
    }

    public long usersCount() {
        return users.countByActiveTrue();
    }

    public long complaintsCount() {
        return complaints.count();
    }

    public long complaintCount(String status) {
        return complaints.countByStatus(status);
    }

    public long userComplaintCount(int userId) {
        return complaints.countByUserId(userId);
    }

    public long userComplaintCount(int userId, String status) {
        return complaints.countByUserIdAndStatus(userId, status);
    }
}
