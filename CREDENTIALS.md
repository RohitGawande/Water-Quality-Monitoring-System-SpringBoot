# Version 4 credentials — database vs website

## MySQL connection (your own account)

| Setting | Default |
|---|---|
| Database | `wqms_v4_demo` |
| Host | `localhost` |
| Port | `3306` |
| Username | `root` (or your chosen MySQL user) |
| Password | Your real MySQL password, not supplied by this project |
| DB_URL | `jdbc:mysql://localhost:3306/wqms_v4_demo?serverTimezone=UTC` |

In STS Run Configurations > Environment set `DB_USERNAME` and `DB_PASSWORD`. `DB_URL` is optional unless your host/port differs. Do not enter a placeholder like YOUR_PASSWORD literally. `PORT` defaults to 8080, `UPLOAD_DIR` defaults to `uploads-v4-demo` relative to the process working directory. The default empty DB_PASSWORD only works if your MySQL account really has no password.

## Local website demo accounts

| Role | Login URL | Email | Password |
|---|---|---|---|
| Citizen | http://127.0.0.1:8080/user-login | `user@wqms.example` | `Citizen@123` |
| Administrator | http://127.0.0.1:8080/admin-login | `admin@wqms.example` | `Admin@123` |

Passwords are case-sensitive. Email is trimmed and lowercased by PortalService. The admin form accepts email, not username. New accounts are created from `/user-register`.

## Initialize or reset

Execute all of `database/schema.sql` in Workbench. It inserts missing demo accounts without resetting passwords of existing accounts. To reset only these two demo accounts, execute `database/reset-demo-accounts.sql` explicitly. Both scripts store salted PBKDF2-HMAC-SHA256 hashes, not the displayed passwords. No plain-text fallback exists. V3 database credentials/rows are not compatible with V4 password matching without migration.

Confirm the active schema and presence of seeded rows:

```sql
USE wqms_v4_demo;
SELECT DATABASE();
SELECT email, is_active, LEFT(password, 21) AS hash_prefix FROM users WHERE email='user@wqms.example';
SELECT email, is_active, LEFT(password, 21) AS hash_prefix FROM admins WHERE email='admin@wqms.example';
```

Both rows should be active (`1`), with prefix beginning `pbkdf2-sha256$600000$`. Do not expose full stored hashes. If login fails, verify the actual running app is V4 and DB_URL points to the new database, then reset these accounts. Reopen the login page after resetting. Never reuse a real password in this demo.
