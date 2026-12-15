# Complete Spring Tool Suite and MySQL setup — V4

## 1. Prerequisites
- JDK 17 or 21 installed (JDK, not just JRE).
- Spring Tool Suite / Spring Tools with Maven support; Maven 3.9.x recommended for command line.
- MySQL Server 8.x running, MySQL Workbench or mysql command line.
- Internet access on first Maven dependency resolution.

## 2. Import the correct project
1. Stop the running V3 instance from the STS console or Boot Dashboard. Do not delete its files or database.
2. Extract the V4 ZIP to a new folder. Do not import the ZIP directly.
3. Open STS, use a clean workspace if you have multiple WQMS projects.
4. File > Import > Maven > Existing Maven Projects > Next. Browse to `WaterQualityMonitoringSystem-Enhanced-v4.0` (contains pom.xml). Select the POM, Finish. Maven coordinates are `com.wqms:water-quality-monitoring-system-v4:4.0.0`.
5. Window > Preferences > Java > Installed JREs: add/select JDK 17 or 21. Project > Properties > Java Build Path: ensure the JDK is available. Right-click project > Maven > Update Project; wait for dependency download and resolve any listed errors.

## 3. Initialize MySQL once
1. Open Workbench and connect to your local MySQL server as root or schema administrator.
2. File > Open SQL Script > choose `database/schema.sql` from V4.
3. Execute the entire script (not merely the selected line). Review output for errors. Refresh Schemas; `wqms_v4_demo` should contain `users`, `admins`, and `complaints`.
4. Optionally execute `database/sample-data.sql` to add a fictional complaint. No requirement to run the reset script for a new DB.
5. Hibernate is configured with `ddl-auto=validate`, so it verifies schema compatibility instead of creating/dropping tables. Do not change to create-drop to hide an error.

If you prefer a restricted MySQL account, an administrator can optionally create one (replace the placeholder with a new local password before executing):

```sql
CREATE USER 'wqms_v4'@'localhost' IDENTIFIED BY 'REPLACE_WITH_YOUR_OWN_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON wqms_v4_demo.* TO 'wqms_v4'@'localhost';
```

Use that username and password in STS. The project does not require a separate account if you already use root locally. Do not commit real credentials. The scripts never drop or modify the V3 database. Existing V3 records and images are not copied automatically.

## 4. Configure STS and run
1. Locate `src/main/java/com/wqms/WaterQualityMonitoringApplication.java`.
2. Run > Run Configurations > Spring Boot App > create a new V4 launch, set project and main type. If you cannot see that configuration type, use Run As > Java Application from the main class or run the executable WAR below.
3. Environment tab > New: `DB_USERNAME` = `root` (or your chosen account); `DB_PASSWORD` = actual MySQL password. Remove old `DB_URL`, `PORT`, `UPLOAD_DIR`, SPRING_PROFILES_ACTIVE and SPRING_DATASOURCE_* settings that may override V4 defaults. If they are required, explicitly set V4 values. Ensure Program Arguments contain no old configuration overrides. No special profile is needed.
4. Choose JDK 17/21 under JRE. Apply, Run. Use the project root as working directory. No external Tomcat server or context path required.
5. Check the console for `Started WaterQualityMonitoringApplication` and embedded Tomcat's configured port. Open `http://127.0.0.1:8080/` in a fresh browser tab. Confirm the footer says V4. Do not open JSP files from the filesystem or use old V3 bookmarks/context paths.
6. Citizen login: `user@wqms.example` / `Citizen@123`. Admin login: `admin@wqms.example` / `Admin@123`. Use separate private windows or sign out before changing roles; login replaces the previous role in that browser session.

## 5. Terminal alternative (Windows PowerShell)
From the project root, set the environment and run:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/wqms_v4_demo?serverTimezone=UTC'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = Read-Host 'Your MySQL password'
mvn clean verify
# Only if BUILD SUCCESS:
java -jar target/water-quality-monitoring-system-v4.war
```

Or use `mvn spring-boot:run`. A WAR is required for JSP support; do not rename it to JAR. The separate `config/env.example.ps1` provides another local start example. Do not run both commands concurrently.

## 6. Functional verification
With V4 running, optionally execute `python tools/smoke_test.py` (Python 3 standard library; read-only checks except session login/logout). Then manually:

1. Register a new fictional citizen with unique email, ten-digit mobile, city/address/location/PIN, matching password. Login, verify dashboard counts.
2. Submit a complaint with valid past/today date and all fields. Repeat with a genuine JPEG/PNG under 5 MB. Confirm receipt and details, image display, history counts.
3. Sign out; log in as administrator. Open Manage Complaints, update the new report to In Progress with remarks. Verify the citizen list.
4. Return to the citizen session, verify updated status/remarks, edit profile and change password. Sign out/in with the new password.
5. Test wrong passwords, anonymous access to admin dashboard, another user's complaint details/image ID, missing form token, fake image, invalid date/PIN and an unknown URL. Expected: validation error, redirect or appropriate HTTP error; no unauthorized data.

## Troubleshooting
| Symptom | Action |
|---|---|
| Access denied for user | Test same MySQL account in Workbench. Check exact DB_USERNAME/DB_PASSWORD in the active launch; do not use website password. |
| Unknown database | Execute all of V4 schema.sql. Check DB_URL and schema name. |
| Schema validation failure | Read first Hibernate error and check V4 tables. Do not alter V3 or disable validation to conceal mismatch. |
| Invalid website login | Ensure footer V4; stop old processes; check CREDENTIALS.md queries; run reset-demo-accounts.sql if needed; ensure DB_URL points to V4; reload correct role login. |
| Whitelabel 404 | Confirm V4 startup/port/footer. Use `/`, `/user-login`, `/admin-login`. V4 custom error route should display status; direct WEB-INF JSP access is intentionally unavailable. If Whitelabel still appears, verify you are not running a previous app. |
| Port 8080 in use | Stop old process or set PORT=8081 and use that port. `netstat -ano \| findstr :8080` identifies Windows listening PID; do not kill unknown processes. |
| 403 or invalid form token | Reload login/form; cookies must be enabled. Sign in again after session expiry. |
| Maven resolution error | Verify connection, Maven settings/proxy and JDK; run `mvn -U clean verify`. |
| JSP error | Ensure WAR packaging, Jasper and Jakarta JSTL dependencies resolved; run packaged WAR to exclude IDE working-directory issues. Inspect first exception. |
| Image write fails | Ensure working directory is writable or set UPLOAD_DIR to a private writable folder. Do not put uploads under static resources. |

Report the first console exception, actual URL, V4 footer presence, and whether SQL setup completed if a problem remains. Do not share real passwords.
