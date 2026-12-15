package com.wqms.controller;
import com.wqms.model.Complaint;
import com.wqms.model.User;
import com.wqms.model.Admin;
import com.wqms.exception.GlobalExceptionHandler;
import com.wqms.config.WebConfig;
import com.wqms.service.PortalService;
import com.wqms.service.UploadStorage;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class PortalControllerTest {
    PortalService service;
    MockMvc mvc;
    @BeforeEach void setup() {
        service = mock(PortalService.class);
        var resolver = new InternalResourceViewResolver("/WEB-INF/jsp/", ".jsp");
        mvc = MockMvcBuilders.standaloneSetup(new PortalController(service, mock(UploadStorage.class)))
                .setControllerAdvice(new GlobalExceptionHandler()).setViewResolvers(resolver).addInterceptors(new WebConfig().sessionCsrfInterceptor()).build();
    }
    @Test void anonymousAdminRedirected() throws Exception {
        mvc.perform(get("/admin-dashboard")).andExpect(redirectedUrl("/admin-login"));
    }
    @Test void citizenCannotUpdateStatus() throws Exception {
        var session = new MockHttpSession(); session.setAttribute("userId", 1); session.setAttribute("csrfToken", "test-token");
        mvc.perform(post("/update-complaint-status").session(session).param("_csrf", "test-token").param("complaintId", "7").param("status", "Resolved"))
                .andExpect(redirectedUrl("/admin-login"));
        verifyNoInteractions(service);
    }
    @Test void differentCitizenCannotReadComplaint() throws Exception {
        var session = new MockHttpSession(); session.setAttribute("userId", 1); session.setAttribute("csrfToken", "test-token");
        Complaint complaint = new Complaint(); complaint.setUserId(2);
        when(service.complaint(7)).thenReturn(Optional.of(complaint));
        mvc.perform(get("/complaint-details").session(session).param("id", "7")).andExpect(status().isNotFound());
    }
    @Test void missingRecordDoesNotShowSuccess() throws Exception {
        var session = new MockHttpSession(); session.setAttribute("adminId", 1); session.setAttribute("csrfToken", "test-token");
        mvc.perform(post("/update-complaint-status").session(session).param("_csrf", "test-token").param("complaintId", "7").param("status", "Resolved"))
                .andExpect(redirectedUrl("/manage-complaints")).andExpect(flash().attributeExists("error"));
    }
    @Test void postWithoutCsrfIsRejected() throws Exception {
        var session = new MockHttpSession(); session.setAttribute("csrfToken", "test-token");
        mvc.perform(post("/user-login").session(session).param("email", "demo@example.com").param("password", "Password@123"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }
    @Test void getInitializesCsrfToken() throws Exception {
        var session = new MockHttpSession();
        mvc.perform(get("/user-login").session(session)).andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertNotNull(session.getAttribute("csrfToken"));
    }
    @Test void citizenLoginSetsSessionAndRedirects() throws Exception {
        User user = new User(); user.setUserId(8); user.setFullName("Demo Citizen");
        user.setEmail("user@wqms.example");
        when(service.loginUser("user@wqms.example", "Citizen@123")).thenReturn(Optional.of(user));
        var session = new MockHttpSession(); session.setAttribute("csrfToken", "token");
        session.setAttribute("adminId", 3);
        mvc.perform(post("/user-login").session(session).param("_csrf", "token")
                .param("email", "user@wqms.example").param("password", "Citizen@123"))
                .andExpect(redirectedUrl("/user-dashboard")).andExpect(request().sessionAttribute("userId", 8))
                .andExpect(request().sessionAttributeDoesNotExist("adminId"));
    }
    @Test void administratorLoginSetsSessionAndRedirects() throws Exception {
        Admin admin = new Admin(); admin.setAdminId(9); admin.setEmail("admin@wqms.example");
        admin.setFullName("Demo Administrator");
        when(service.loginAdmin("admin@wqms.example", "Admin@123")).thenReturn(Optional.of(admin));
        var session = new MockHttpSession(); session.setAttribute("csrfToken", "token");
        mvc.perform(post("/admin-login.jsp").session(session).param("_csrf", "token")
                .param("email", "admin@wqms.example").param("password", "Admin@123"))
                .andExpect(redirectedUrl("/admin-dashboard")).andExpect(request().sessionAttribute("adminId", 9));
    }
    @Test void wrongPasswordReturnsLoginView() throws Exception {
        when(service.loginUser("user@wqms.example", "incorrect")).thenReturn(Optional.empty());
        var session = new MockHttpSession(); session.setAttribute("csrfToken", "token");
        mvc.perform(post("/user-login").session(session).param("_csrf", "token")
                .param("email", "user@wqms.example").param("password", "incorrect"))
                .andExpect(status().isOk()).andExpect(view().name("user-login"))
                .andExpect(model().attributeExists("error"));
    }
    @Test void homeAliasReturnsIndexView() throws Exception {
        mvc.perform(get("/home")).andExpect(view().name("index"));
    }
}
