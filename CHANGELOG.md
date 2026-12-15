# V3-to-V4 changelog

Baseline: 49 files. V4: 57 files. Created: 8; modified: 30; removed: 0; unchanged: 19. Comparison uses relative paths and SHA-256 content hashes. Root directory renamed to WaterQualityMonitoringSystem-Enhanced-v4.0.

## Created

| File | Reason |
|---|---|
| `database/reset-demo-accounts.sql` | Explicit reset of two demo accounts with verified hashes. |
| `src/main/java/com/wqms/config/LegacyJspRedirectFilter.java` | Redirect legacy .jsp URLs before JSP servlet dispatch. |
| `src/main/java/com/wqms/controller/PortalErrorController.java` | Explicit servlet error endpoint and HTTP status preservation. |
| `src/main/java/com/wqms/util/PasswordHasher.java` | JDK-only salted PBKDF2 hashing and verification. |
| `src/test/java/com/wqms/config/LegacyJspRedirectFilterTest.java` | Test context/query preservation, method-preserving redirect and pass-through. |
| `src/test/java/com/wqms/util/PasswordHasherTest.java` | Test salt, invalid hashes and SQL credential consistency. |
| `tools/VerifyPasswords.java` | Runnable JDK-only credential verification. |
| `tools/smoke_test.py` | Optional real HTTP checks of running app. |

## Modified

| File | Reason |
|---|---|
| `.gitignore` | Exclude V4 private uploads. |
| `CHANGELOG.md` | Exact baseline-to-delivery file inventory. |
| `CREDENTIALS.md` | Separate DB and website logins, new schema, explicit reset. |
| `INTERVIEW_OVERVIEW.md` | Actual V4 code and honest verification explanations. |
| `PROJECT_ARCHITECTURE.md` | Document new filter, error and hashing components and workflow. |
| `PROJECT_AUDIT.md` | Independent V3 assessment and severity. |
| `README.md` | V4 features, setup and limitations. |
| `SETUP_GUIDE.md` | Detailed STS/MySQL and troubleshooting procedure. |
| `TEST_REPORT.md` | Record actual commands and blocked verification. |
| `config/env.example.ps1` | Point to V4 schema and configure local run. |
| `database/sample-data.sql` | Target V4 schema. |
| `database/schema.sql` | New schema, hashed demo accounts; no password reset on rerun. |
| `pom.xml` | V4 coordinates and WAR filename; retain published Boot baseline. |
| `src/main/java/com/wqms/controller/PortalController.java` | Legacy mappings, profile POST aliases and required registration validation. |
| `src/main/java/com/wqms/exception/GlobalExceptionHandler.java` | Include actual error status in shared JSP. |
| `src/main/java/com/wqms/service/PortalService.java` | Hash registered/changed passwords and verify hashes for both roles. |
| `src/main/resources/application.properties` | New database/upload/app identity; optional port; disable default Whitelabel. |
| `src/main/resources/static/css/portal.css` | Moderate teal accent, radius, contrast and error layout refinements. |
| `src/main/webapp/WEB-INF/jsp/admin-dashboard.jsp` | Label active-citizen count accurately. |
| `src/main/webapp/WEB-INF/jsp/admin-login.jsp` | V4 demo guidance and input length limits. |
| `src/main/webapp/WEB-INF/jsp/error.jsp` | Safe status display and clear login/home navigation. |
| `src/main/webapp/WEB-INF/jsp/fragments/footer.jsp` | Visible V4 identity marker. |
| `src/main/webapp/WEB-INF/jsp/manage-complaints.jsp` | Align remarks length with server validation. |
| `src/main/webapp/WEB-INF/jsp/profile.jsp` | Align profile field lengths with backend limits. |
| `src/main/webapp/WEB-INF/jsp/report-issue.jsp` | Local date default/max and input length limits. |
| `src/main/webapp/WEB-INF/jsp/user-login.jsp` | V4 demo guidance and input length limits. |
| `src/main/webapp/WEB-INF/jsp/user-register.jsp` | Align field length constraints. |
| `src/test/java/com/wqms/controller/PortalControllerTest.java` | Add both login/session paths, rejection, alias checks; advice. |
| `src/test/java/com/wqms/service/PortalServiceTest.java` | Test hashed passwords and normalization. |
| `tools/static_check.py` | Check V4 schema, hashing, error controller, mappings and files. |

## Removed

None.

## Unchanged files (byte-identical)

- `src/main/java/com/wqms/WaterQualityMonitoringApplication.java`
- `src/main/java/com/wqms/config/WebConfig.java`
- `src/main/java/com/wqms/model/Admin.java`
- `src/main/java/com/wqms/model/Complaint.java`
- `src/main/java/com/wqms/model/ComplaintStatus.java`
- `src/main/java/com/wqms/model/User.java`
- `src/main/java/com/wqms/repository/AdminRepository.java`
- `src/main/java/com/wqms/repository/ComplaintRepository.java`
- `src/main/java/com/wqms/repository/UserRepository.java`
- `src/main/java/com/wqms/service/UploadStorage.java`
- `src/main/webapp/WEB-INF/jsp/complaint-details.jsp`
- `src/main/webapp/WEB-INF/jsp/fragments/admin-navbar.jsp`
- `src/main/webapp/WEB-INF/jsp/fragments/user-navbar.jsp`
- `src/main/webapp/WEB-INF/jsp/index.jsp`
- `src/main/webapp/WEB-INF/jsp/manage-users.jsp`
- `src/main/webapp/WEB-INF/jsp/my-complaints.jsp`
- `src/main/webapp/WEB-INF/jsp/user-dashboard.jsp`
- `src/test/java/com/wqms/service/UploadStorageTest.java`
- `tools/ParseSources.java`

No baseline source files removed. All baseline business features remain represented in source; full runtime behavior requires local verification.
