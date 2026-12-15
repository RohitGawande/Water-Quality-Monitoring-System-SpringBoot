# Water Quality Monitoring System — Version 4.0

Interview-oriented, local Java web application for reporting water supply problems and tracking administrative resolution. The project demonstrates Spring MVC, JSP/JSTL, Spring Data JPA, Hibernate, MySQL, session authentication, validation and layered application design. Version 3 is the only baseline used for this edition.

## Start here

1. Stop any older WQMS process. Extract this project and import the folder containing `pom.xml` into Spring Tool Suite as an Existing Maven Project.
2. In MySQL Workbench, connect as root (or a user authorized to create the demo schema) and execute **all of `database/schema.sql`**. It creates `wqms_v4_demo`, three tables and two fictional accounts with hashed passwords. Optionally run `database/sample-data.sql`.
3. In STS, create a fresh Spring Boot run configuration for `com.wqms.WaterQualityMonitoringApplication`. On Environment, set `DB_USERNAME=root` and `DB_PASSWORD` to your actual MySQL password. Remove stale V3 `DB_URL`, `PORT` or `UPLOAD_DIR` overrides. See SETUP_GUIDE.md for full details.
4. Maven > Update Project. Run the application as Spring Boot App. Wait for the console to show the application started and Tomcat listening on port 8080. Open **http://127.0.0.1:8080/**.
5. Select the appropriate login page and use the fictional credentials below. If a demo account's password was changed, explicitly run `database/reset-demo-accounts.sql`.

| Role | Email | Website password |
|---|---|---|
| Citizen | user@wqms.example | Citizen@123 |
| Administrator | admin@wqms.example | Admin@123 |

These passwords are not your MySQL password. Both seed hashes were independently checked against the actual Java password-matching implementation. Full HTTP and MySQL execution remain unverified in the build environment; see TEST_REPORT.md.

## Features retained

- Citizen registration, login/logout, dashboard, complaint submission with optional JPEG/PNG image, own complaint list/details, profile editing and password changes.
- Administrator login/logout, aggregate dashboard, complaint list/details, status and remarks updates, citizen directory.
- Four complaint states: Pending, In Progress, Resolved, Rejected.
- Server-side validation, CSRF tokens, session checks, ownership checks, escaped JSP output and private image access.

## Stack

JDK 17 or 21 (Java 17 target), Spring Boot 3.5.16, Maven 3.9.x recommended, JSP/JSTL, embedded Tomcat 10.1, Spring MVC, JPA/Hibernate, MySQL 8.x. Executable WAR (not executable JAR); no external Tomcat needed. Spring Boot 3.5.16 is a published release, but the 3.5 OSS line has reached end of support; retained deliberately for baseline compatibility and local interview practice. Upgrade and reassess security before deployment.

## Project structure

```
src/main/java/com/wqms/
  config/       Session/CSRF and legacy URL handling
  controller/   MVC endpoints and custom error page
  service/      Business operations and image storage
  repository/   Spring Data JPA interfaces
  model/        JPA entities and status enum
  exception/    Selected MVC error handling
  util/         Java password hashing
src/main/resources/        Application properties and CSS
src/main/webapp/WEB-INF/jsp/ JSP views and fragments
src/test/java/             JUnit and MockMvc tests
 database/                 Schema, optional sample and reset SQL
 tools/                    Static checks and local smoke test
 config/                   PowerShell environment example
```

Browser -> DispatcherServlet -> PortalController -> PortalService -> Repository -> Hibernate/JDBC -> MySQL. MVC returns logical view names and models to JSP. See PROJECT_ARCHITECTURE.md and INTERVIEW_OVERVIEW.md.

## Build and run from a terminal

Set DB_USERNAME and DB_PASSWORD in the current shell, then execute `mvn clean verify`, followed by `java -jar target/water-quality-monitoring-system-v4.war`. Or run `mvn spring-boot:run` from the project root. No Maven wrapper is included. Use `python tools/smoke_test.py` against the running server for read-only HTTP checks.

## Documentation

SETUP_GUIDE.md, CREDENTIALS.md, PROJECT_AUDIT.md, CHANGELOG.md, PROJECT_ARCHITECTURE.md, INTERVIEW_OVERVIEW.md, TEST_REPORT.md.

## Limitations

Local fictional data only, loopback binding, publicly documented demo accounts. No production-grade rate limiting, HTTPS or external identity service. Version 3 data/uploads are deliberately not migrated automatically and remain untouched. No sensor integration, official municipality integration, complaint deletion or account administration beyond the existing read-only citizen directory. No screenshots or successful full build are claimed. Future work may include pagination, a supported Boot release, deployment hardening and a tested migration.
