-- Explicit reset of the two fictional accounts only. Run schema.sql first.
USE wqms_v4_demo;
INSERT INTO users (full_name,email,mobile,password,address,city,location,pincode,is_active)
VALUES ('Demo Citizen','user@wqms.example','9000000001','pbkdf2-sha256$600000$er7NU02JBH2wiT93ZzyjfQ==$TdgcTXoOZgHTZIMYm/PIf5KM8pApkj4ZSh92NM42EsA=','Demo address','Nagpur','Demo area','440001',TRUE)
ON DUPLICATE KEY UPDATE password=VALUES(password),is_active=TRUE;
INSERT INTO admins (username,email,password,full_name,is_active)
VALUES ('demo-admin','admin@wqms.example','pbkdf2-sha256$600000$iYYjSzrTWVM1BDzbpVoFMg==$ZsvvftAYSY0dRe2lErAHeAjJPSFwVPzoJbEVtCpTBeA=','Demo Administrator',TRUE)
ON DUPLICATE KEY UPDATE password=VALUES(password),is_active=TRUE;
SELECT user_id,email,is_active FROM users WHERE email='user@wqms.example';
SELECT admin_id,email,is_active FROM admins WHERE email='admin@wqms.example';
