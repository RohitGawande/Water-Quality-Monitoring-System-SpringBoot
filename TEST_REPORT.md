# V4 verification report

## Actual checks executed in the project root

| Command | Actual result | Scope |
|---|---|---|
| `java -version` | OpenJDK 21.0.12.1 | Available JDK |
| `java tools/ParseSources.java src` | 21 Java files; 0 syntax errors | Java 17 parser only; not dependency-aware compilation |
| `python tools/static_check.py` | 30 GET aliases, 17 POST aliases; 9 forms, 61 static context-relative links, 20 includes, 16 JSPs; 0 static errors | Literal route/view/resource consistency; not JSP compilation or runtime |
| `javac --release 17 -d /tmp/wqms-v4-verify src/main/java/com/wqms/util/PasswordHasher.java tools/VerifyPasswords.java` | Exit 0 | Actual JDK-only compilation |
| `java -cp /tmp/wqms-v4-verify VerifyPasswords` | 16 assertions passed | Both demo passwords against each SQL script; wrong passwords, malformed/plaintext/null hashes, salted new passwords |
| `python -m py_compile tools/smoke_test.py` | Exit 0 | Python syntax; no HTTP execution |
| `mvn clean verify` | Exit 127, `mvn: command not found` | Full dependency-aware build blocked |
| Maven Central connectivity probe | DNS resolution failure | Dependencies cannot be fetched in this environment |
| MySQL executable check | No mysql/mysqld/mariadbd found | Database scripts and persistence not executed |

25 JUnit methods are supplied (service, controller, upload, password and legacy route filter tests). None of these Maven/JUnit tests ran here. The separate standalone 16 password assertions actually ran. No WAR, database integration results, browser screenshots, JSP rendering or end-to-end authentication results are claimed.

## Reproduce locally

With JDK, Maven, network and MySQL 8 available: execute schema.sql, configure DB_PASSWORD, run `mvn clean verify`, start the app, execute `python tools/smoke_test.py`. This checks the V4 homepage marker, CSS, legacy URL, custom 404, both real demo logins/wrong-password paths, dashboard links and logout. It does not modify complaint or account records. Follow the manual end-to-end test steps in SETUP_GUIDE.md for registration, complaint creation, images, admin updates, profile and password changes, and cross-user access.

Optional standalone password verification on Windows PowerShell (from project root):

```powershell
New-Item -ItemType Directory -Force target/password-check | Out-Null
javac --release 17 -d target/password-check src/main/java/com/wqms/util/PasswordHasher.java tools/VerifyPasswords.java
java -cp target/password-check VerifyPasswords
```

A successful independent password check proves consistency with the SQL seed text, not that MySQL inserted it or that an HTTP login succeeded. Verify both locally before an interview.
