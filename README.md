# Water Quality Monitoring System

A Spring Boot web application for reporting water supply issues and tracking how administrators resolve them. Citizens can submit a complaint with location details and an optional photo. Administrators can review complaints, update their status, and add remarks.

**Portfolio project · Version 4.0**

**Rohit Gawande** · Java Backend Development · Nagpur, India  
[LinkedIn](https://www.linkedin.com/in/rohit-gawande-b079192a9/) · [GitHub](https://github.com/RohitGawande)
<!-- Once your portfolio is live, add · [Portfolio](YOUR_LIVE_PORTFOLIO_URL) to the line above. -->

## About me

I'm a Computer Science and Engineering graduate with experience as an Application Support Consultant at IRIS Business Services. I supported an enterprise XBRL application, monitored workflows, and used SQL to validate and extract data for support requests.

I'm pursuing **Junior Java Developer** and **Associate Software Engineer** roles, with a focus on Java backend development. I built this project to work through a complete application flow, from validating a browser form to storing a complaint in MySQL and showing its updated status to the citizen.

<!--
## Application screenshots

### Citizen dashboard

Citizens can review their own complaints and see the latest status.

![Citizen dashboard with a summary of submitted complaints](docs/screenshots/citizen-dashboard.png)

### Report a water issue

The form collects the issue details, location, and optional photo evidence.

![Water issue report form with location and photo fields](docs/screenshots/report-issue.png)

### Administrator complaint management

Administrators can review complaints and update their status and remarks.

![Administrator complaint management page](docs/screenshots/admin-complaints.png)
-->

## What the application does

| Role | Workflow |
| --- | --- |
| **Citizen** | Register, sign in, submit a water complaint, attach an optional JPEG or PNG, and track submitted complaints. |
| **Administrator** | Review dashboard counts, inspect complaints, update status and remarks, and view the citizen directory. |

A complaint starts as **Pending**. An administrator can mark it **In Progress**, **Resolved**, or **Rejected**. Citizens can view updates for their own complaints.

## How I built it

I used my earlier JDBC and Servlet implementation as the starting point for this Spring Boot version. The application separates HTTP handling, business logic, and database access across controller, service, and repository layers.

**Complaint submission flow**

```text
JSP form → Spring MVC controller → Service → Spring Data JPA repository → MySQL
```

- **Spring MVC and JSP/JSTL** handle browser requests, form submissions, and views.
- **Spring Data JPA and Hibernate** persist users, administrators, and complaints in MySQL.
- **Session checks, CSRF tokens, and ownership checks** protect user actions and complaint access. Passwords are stored as salted PBKDF2 hashes.
- **Image storage** keeps uploaded complaint photos outside the public static folder. Image requests go through the application's access checks.

See the [architecture guide](PROJECT_ARCHITECTURE.md) for package responsibilities and request flow.

## Tech stack

| Area | Technologies |
| --- | --- |
| Language and framework | Java 17 target, Spring Boot 3.5.16, Spring MVC |
| Persistence | Spring Data JPA, Hibernate, MySQL 8 |
| Views | JSP, JSTL, HTML, CSS |
| Build and runtime | Maven, executable WAR, embedded Tomcat |
| Tests | JUnit, MockMvc, Python smoke checks |

## Run locally

**Prerequisites** · JDK 17 or 21, Maven, and MySQL 8. Spring Tool Suite is optional.

1. Clone the repository and enter the project folder.

   ```powershell
   git clone https://github.com/RohitGawande/Water-Quality-Monitoring-System-SpringBoot.git
   cd Water-Quality-Monitoring-System-SpringBoot
   ```

2. In MySQL Workbench, execute all of [`database/schema.sql`](database/schema.sql). It creates the `wqms_v4_demo` schema and seeds two fictional accounts. Run [`database/sample-data.sql`](database/sample-data.sql) if you want an example complaint.
3. Set your MySQL credentials and start the application in PowerShell.

   ```powershell
   $env:DB_USERNAME = 'root'
   $env:DB_PASSWORD = Read-Host 'Enter your local MySQL password'
   mvn spring-boot:run
   ```

   Replace `root` if you use a different local MySQL account. If you use STS, import the folder containing `pom.xml` as an **Existing Maven Project** and follow the [STS setup guide](SETUP_GUIDE.md).
4. Open [http://127.0.0.1:8080/](http://127.0.0.1:8080/) and use the accounts in the [local demo login guide](CREDENTIALS.md).

## Build and test

```powershell
mvn clean verify
```

After a successful build, you can run the packaged application with:

```powershell
java -jar target/water-quality-monitoring-system-v4.war
```

With the application running, `python tools/smoke_test.py` checks the homepage, login flows, and dashboard access. See the [verification report](TEST_REPORT.md) for the checks recorded for this version and the checks that still need a full local runtime.

## Project scope

Version 4.0 is a local demonstration with fictional data and a loopback-only server binding. It uses Spring Boot 3.5.16 for baseline compatibility. The [Spring Boot 3.5 release line has ended open-source support](https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now/), so upgrade and reassess the application before any public deployment.

[Setup guide](SETUP_GUIDE.md) · [Architecture](PROJECT_ARCHITECTURE.md) · [Interview walkthrough](INTERVIEW_OVERVIEW.md) · [Changelog](CHANGELOG.md)


## Try the complaint workflow

1. Sign in as a citizen and submit a fictional water supply complaint.
2. Sign out, then sign in as an administrator and open **Manage Complaints**.
3. Change the complaint status to **In Progress** and add a short remark.
4. Sign back in as the citizen and confirm the updated status and remark appear in the complaint details.
