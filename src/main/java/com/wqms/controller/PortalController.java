package com.wqms.controller;

import com.wqms.model.Complaint;
import com.wqms.model.User;
import com.wqms.model.Admin;
import com.wqms.service.PortalService;
import com.wqms.service.UploadStorage;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import com.wqms.model.ComplaintStatus;
import jakarta.validation.Valid;
import java.io.IOException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PortalController {
    private final PortalService service;
    private final UploadStorage uploadStorage;

    public PortalController(PortalService service, UploadStorage uploadStorage) {
        this.service = service;
        this.uploadStorage = uploadStorage;
    }

    @InitBinder("user")
    public void bindUser(WebDataBinder binder) {
        binder.setAllowedFields("fullName", "email", "mobile", "password", "address", "city", "location", "pincode");
    }

    @InitBinder("complaint")
    public void bindComplaint(WebDataBinder binder) {
        binder.setAllowedFields("title", "issueType", "description", "waterSource", "locationArea", "fullAddress", "pincode", "issueDate", "severity");
    }

    private void resetLoginSession(HttpServletRequest request, HttpSession session) {
        java.util.Collections.list(session.getAttributeNames()).forEach(session::removeAttribute);
        request.changeSessionId();
    }

    @GetMapping({"/", "/index", "/index.jsp", "/home"})
    public String home() {
        return "index";
    }

    @GetMapping({"/user-login", "/user-login.jsp"})
    public String userLogin() {
        return "user-login";
    }

    @PostMapping({"/user-login", "/user-login.jsp"})
    public String userLoginPost(@RequestParam String email,
                                @RequestParam String password,
                                HttpSession session, HttpServletRequest request,
                                Model model) {
        return service.loginUser(email, password).map(user -> {
            resetLoginSession(request, session);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getFullName());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("role", "user");
            return "redirect:/user-dashboard";
        }).orElseGet(() -> {
            model.addAttribute("error", "Invalid email or password");
            return "user-login";
        });
    }

    @GetMapping({"/user-register", "/user-register.jsp"})
    public String register() {
        return "user-register";
    }

    @PostMapping({"/user-register", "/user-register.jsp"})
    public String registerPost(@Valid @ModelAttribute User user,
                               BindingResult result,
                               @RequestParam String confirmPassword,
                               Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors() || user.getCity() == null || user.getCity().isBlank()
                || user.getAddress() == null || user.getAddress().isBlank()
                || user.getLocation() == null || user.getLocation().isBlank()
                || user.getPincode() == null || !user.getPincode().matches("[0-9]{6}")) {
            model.addAttribute("error", "Please check all required fields, mobile number and six-digit PIN.");
            return "user-register";
        }
        if (service.emailExists(user.getEmail())) {
            model.addAttribute("error", "Email already registered");
            return "user-register";
        }
        if (!PortalService.validPassword(user.getPassword())) {
            model.addAttribute("error", "Use a password of at least 8 characters and at most 72 characters.");
            return "user-register";
        }
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            return "user-register";
        }
        service.register(user);
        redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
        return "redirect:/user-login";
    }

    @GetMapping({"/user-dashboard", "/user-dashboard.jsp"})
    public String userDashboard(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/user-login";

        model.addAttribute("complaints", service.userComplaints(userId));
        model.addAttribute("totalCount", service.userComplaintCount(userId));
        model.addAttribute("pendingCount", service.userComplaintCount(userId, "Pending"));
        model.addAttribute("inProgressCount", service.userComplaintCount(userId, "In Progress"));
        model.addAttribute("resolvedCount", service.userComplaintCount(userId, "Resolved"));
        model.addAttribute("rejectedCount", service.userComplaintCount(userId, "Rejected"));
        return "user-dashboard";
    }

    @GetMapping({"/my-complaints", "/my-complaints.jsp"})
    public String myComplaints(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/user-login";
        model.addAttribute("complaints", service.userComplaints(userId));
        return "my-complaints";
    }

    @GetMapping({"/report-issue", "/report-issue.jsp"})
    public String report(HttpSession session) {
        return session.getAttribute("userId") == null
                ? "redirect:/user-login" : "report-issue";
    }

    @PostMapping({"/report-issue", "/report-issue.jsp"})
    public String reportPost(@Valid @ModelAttribute Complaint complaint,
                             BindingResult result,
                             @RequestParam(value = "image", required = false) MultipartFile image,
                             HttpSession session,
                             Model model, RedirectAttributes redirectAttributes) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/user-login";
        if (result.hasErrors()) {
            model.addAttribute("error", "Check all required fields, six-digit PIN, severity, and issue date (not in the future).");
            return "report-issue";
        }
        try {
            complaint.setImagePath(uploadStorage.saveImage(image));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "report-issue";
        } catch (IOException exception) {
            model.addAttribute("error", "Image could not be saved. Try a valid JPEG or PNG.");
            return "report-issue";
        }
        complaint.setUserId(userId);
        complaint.setStatus(ComplaintStatus.PENDING.getLabel());
        try { service.saveComplaint(complaint); }
        catch (RuntimeException failure) { uploadStorage.deleteImage(complaint.getImagePath()); throw failure; }
        redirectAttributes.addFlashAttribute("success", "Complaint reported successfully.");
        return "redirect:/report-issue";
    }

    @GetMapping({"/profile", "/profile.jsp", "/user-profile"})
    public String profile(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/user-login";
        User user = service.user(userId).orElse(null);
        if (user == null) { session.invalidate(); return "redirect:/user-login"; }
        model.addAttribute("user", user);
        return "profile";
    }

    @GetMapping({"/edit-profile", "/edit-profile.jsp"})
    public String editProfile(HttpSession session, Model model) {
        return profile(session, model);
    }

    @PostMapping({"/user-profile", "/edit-profile", "/profile", "/profile.jsp", "/edit-profile.jsp"})
    public String updateProfile(@RequestParam String fullName, @RequestParam String mobile,
                                @RequestParam(required = false) String address,
                                @RequestParam(required = false) String city,
                                @RequestParam(required = false) String location,
                                @RequestParam(required = false) String pincode,
                                HttpSession session, RedirectAttributes flash) {
        Integer id = (Integer) session.getAttribute("userId");
        if (id == null) return "redirect:/user-login";
        if (fullName.isBlank() || fullName.length() > 150 || !mobile.matches("[0-9]{10}")
                || tooLong(address, 2000) || tooLong(city, 100) || tooLong(location, 150)
                || (pincode != null && !pincode.matches("^$|[0-9]{6}"))) {
            flash.addFlashAttribute("error", "Check name, mobile, address and PIN fields.");
            return "redirect:/profile";
        }
        User user = service.user(id).orElse(null);
        if (user == null) { session.invalidate(); return "redirect:/user-login"; }
        user.setFullName(fullName.trim());
        user.setMobile(mobile);
        user.setAddress(address);
        user.setCity(city);
        user.setLocation(location);
        user.setPincode(pincode);
        service.saveUser(user);
        session.setAttribute("userName", user.getFullName());
        flash.addFlashAttribute("success", "Profile updated.");
        return "redirect:/profile";
    }

    private boolean tooLong(String value, int limit) { return value != null && value.length() > limit; }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword, @RequestParam String newPassword,
                                 @RequestParam String confirmPassword, HttpSession session, RedirectAttributes flash) {
        Integer id = (Integer) session.getAttribute("userId");
        if (id == null) return "redirect:/user-login";
        if (!newPassword.equals(confirmPassword) || !PortalService.validPassword(newPassword)) {
            flash.addFlashAttribute("error", "New passwords must match and be at least 8 characters (maximum 72 characters).");
        } else if (!service.changePassword(id, currentPassword, newPassword)) {
            flash.addFlashAttribute("error", "Current password is incorrect.");
        } else {
            flash.addFlashAttribute("success", "Password updated.");
        }
        return "redirect:/profile";
    }

    @GetMapping({"/admin-login", "/admin-login.jsp"})
    public String adminLogin() {
        return "admin-login";
    }

    @PostMapping({"/admin-login", "/admin-login.jsp"})
    public String adminLoginPost(@RequestParam String email,
                                 @RequestParam String password,
                                 HttpSession session, HttpServletRequest request,
                                 Model model) {
        return service.loginAdmin(email, password).map((Admin admin) -> {
            resetLoginSession(request, session);
            session.setAttribute("adminId", admin.getAdminId());
            session.setAttribute("adminName", admin.getFullName());
            session.setAttribute("adminEmail", admin.getEmail());
            session.setAttribute("role", "admin");
            return "redirect:/admin-dashboard";
        }).orElseGet(() -> {
            model.addAttribute("error", "Invalid admin credentials");
            return "admin-login";
        });
    }

    @GetMapping({"/admin-dashboard", "/admin-dashboard.jsp"})
    public String adminDashboard(HttpSession session, Model model) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin-login";
        model.addAttribute("totalUsers", service.usersCount());
        model.addAttribute("totalComplaints", service.complaintsCount());
        model.addAttribute("pendingComplaints", service.complaintCount("Pending"));
        model.addAttribute("inProgressComplaints", service.complaintCount("In Progress"));
        model.addAttribute("resolvedComplaints", service.complaintCount("Resolved"));
        model.addAttribute("rejectedComplaints", service.complaintCount("Rejected"));
        return "admin-dashboard";
    }

    @GetMapping({"/manage-complaints", "/manage-complaints.jsp"})
    public String manageComplaints(HttpSession session, Model model) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin-login";
        model.addAttribute("complaints", service.allComplaints());
        return "manage-complaints";
    }

    @GetMapping({"/manage-users", "/manage-users.jsp"})
    public String manageUsers(HttpSession session, Model model) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin-login";
        model.addAttribute("users", service.allUsers());
        return "manage-users";
    }

    @GetMapping({"/complaint-details", "/complaint-details.jsp"})
    public String details(@RequestParam int id, HttpSession session, Model model) {
        if (session.getAttribute("adminId") == null && session.getAttribute("userId") == null) {
            return "redirect:/user-login";
        }
        Complaint complaint = authorizedComplaint(id, session);
        model.addAttribute("complaint", complaint);
        return "complaint-details";
    }

    private Complaint authorizedComplaint(int id, HttpSession session) {
        Complaint complaint = service.complaint(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Integer userId = (Integer) session.getAttribute("userId");
        if (session.getAttribute("adminId") == null && (userId == null || complaint.getUserId() != userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return complaint;
    }

    @GetMapping("/complaint-image")
    public ResponseEntity<Resource> complaintImage(@RequestParam int id, HttpSession session) {
        Complaint complaint = authorizedComplaint(id, session);
        Path path = uploadStorage.resolveImage(complaint.getImagePath());
        if (path == null) return ResponseEntity.notFound().build();
        MediaType type = path.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(new FileSystemResource(path));
    }

    @PostMapping("/update-complaint-status")
    public String updateComplaintStatus(@RequestParam int complaintId,
                                        @RequestParam String status,
                                        @RequestParam(value = "adminRemarks", required = false) String adminRemarks,
                                        @RequestParam(value = "remarks", required = false) String remarks,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        if (session.getAttribute("adminId") == null) return "redirect:/admin-login";
        boolean updated = service.updateStatus(complaintId, status, adminRemarks == null ? remarks : adminRemarks);
        redirectAttributes.addFlashAttribute(updated ? "success" : "error", updated ? "Complaint status updated." : "Unknown complaint, invalid status or remarks too long.");
        return "redirect:/manage-complaints";
    }

    @PostMapping("/user-logout")
    public String userLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/user-login";
    }

    @PostMapping("/admin-logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin-login";
    }
}
