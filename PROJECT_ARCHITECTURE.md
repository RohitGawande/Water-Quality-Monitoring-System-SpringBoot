# V4 architecture and code navigation

```
Browser -> LegacyJspRedirectFilter (legacy public .jsp URLs only)
        -> DispatcherServlet -> WebConfig CSRF interceptor
        -> PortalController -> PortalService -> JPA repositories
        -> Hibernate -> MySQL
        <- Model + logical view name -> JSP/JSTL -> HTML
```

- `WaterQualityMonitoringApplication`: Spring Boot main and servlet initializer; embedded Tomcat.
- `config/LegacyJspRedirectFilter`: redirects known old JSP URLs before servlet mapping; preserves query string and POST body via 307. Internal WEB-INF JSP paths remain unaffected.
- `config/WebConfig`: initializes session CSRF token, checks POST token, sets security headers.
- `controller/PortalController`: request mappings, binding allowlists, validation, session role checks and redirects, model population.
- `controller/PortalErrorController`: `/error` for servlet errors with HTTP status; `exception/GlobalExceptionHandler`: selected MVC exception paths.
- `service/PortalService`: email normalization, business rules, persistence, dashboard counts. `util/PasswordHasher`: random 16-byte salt, PBKDF2-HMAC-SHA256 with 600,000 iterations, 256-bit key, constant-time comparison. Stored format `algorithm$iterations$salt$hash`. No plaintext fallback or full security framework.
- `service/UploadStorage`: decoded JPEG/PNG validation, size/pixel limits, UUID filename, controlled path resolution. Images stored privately on disk; complaint stores filename.
- `model`: User, Admin, Complaint and ComplaintStatus. Complaint has integer userId plus SQL foreign key, not a JPA relationship. Reporter display fields are transient.
- `repository`: Spring Data JpaRepository interfaces, derived queries. SQL tables use unique emails and indexed complaint foreign key/status.
- `WEB-INF/jsp`: views inaccessible directly from browser; controller logical names resolve using prefix/suffix. CSS is served by Boot static resource handler.

## Workflow map (actual files)
| User action | Controller method | Service/repository | Result |
|---|---|---|---|
| POST /user-register | registerPost | emailExists, register -> UserRepository.save | Redirect to user-login; flash success |
| POST /user-login | userLoginPost | loginUser -> findByEmailAndActiveTrue -> PasswordHasher.matches | Session userId/userName/userEmail/role; redirect dashboard |
| GET /user-dashboard | userDashboard | userComplaints / userComplaintCount -> ComplaintRepository | Model counts and complaints -> user-dashboard.jsp |
| POST /report-issue | reportPost | UploadStorage.saveImage, saveComplaint -> ComplaintRepository.save | Pending report, redirect report form |
| GET /my-complaints | myComplaints | userComplaints -> findByUserIdOrderByCreatedAtDesc | my-complaints.jsp |
| GET /complaint-details?id=... | details | authorizedComplaint -> complaint -> findById, reporter lookup | complaint-details.jsp or 404 |
| GET /complaint-image?id=... | complaintImage | authorizedComplaint, UploadStorage.resolveImage | image response or 404 |
| GET /profile, POST /user-profile | profile, updateProfile | user, saveUser -> UserRepository | profile.jsp or redirect |
| POST /change-password | changePassword | changePassword -> findById, hash new password, save | redirect profile |
| POST /admin-login | adminLoginPost | loginAdmin -> AdminRepository.findByEmailAndActiveTrue, hash match | session adminId/adminName/adminEmail/role; redirect dashboard |
| GET /admin-dashboard | adminDashboard | counts -> repositories | admin-dashboard.jsp |
| GET /manage-complaints | manageComplaints | allComplaints, reporter lookup | manage-complaints.jsp |
| POST /update-complaint-status | updateComplaintStatus | updateStatus -> ComplaintRepository.findById/save | flash success/error, redirect list |
| GET /manage-users | manageUsers | allUsers -> UserRepository.findAll | manage-users.jsp |
| POST /user-logout or /admin-logout | userLogout/adminLogout | invalidate session | redirect role login |

Transactions wrap persistence methods; image is deleted on complaint save exception where possible. Session role reset clears old attributes and changes session ID at login. Error page renders escaped messages; unexpected errors should not expose stack traces to users. This is a local project, not production authentication.
