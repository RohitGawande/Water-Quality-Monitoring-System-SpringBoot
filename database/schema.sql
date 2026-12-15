CREATE DATABASE IF NOT EXISTS wqms_v4_demo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wqms_v4_demo;

CREATE TABLE IF NOT EXISTS users (
  user_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(150) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE,
  mobile VARCHAR(20) NOT NULL,
  password VARCHAR(255) NOT NULL,
  address TEXT,
  city VARCHAR(100),
  location VARCHAR(150),
  pincode VARCHAR(20),
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS admins (
  admin_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100),
  email VARCHAR(190) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  full_name VARCHAR(150),
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS complaints (
  complaint_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  title VARCHAR(200) NOT NULL,
  issue_type VARCHAR(100),
  description TEXT,
  water_source VARCHAR(150),
  location_area VARCHAR(150),
  full_address TEXT,
  pincode VARCHAR(20),
  issue_date DATE,
  severity VARCHAR(40),
  image_path VARCHAR(500),
  status VARCHAR(40) NOT NULL DEFAULT 'Pending',
  admin_remarks TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_complaints_user_created (user_id, created_at),
  INDEX idx_complaints_status (status),
  CONSTRAINT fk_complaints_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);


-- Fictional demo accounts. Existing accounts are not reset on rerun.
INSERT INTO users (full_name,email,mobile,password,address,city,location,pincode,is_active)
VALUES ('Demo Citizen','user@wqms.example','9000000001','pbkdf2-sha256$600000$er7NU02JBH2wiT93ZzyjfQ==$TdgcTXoOZgHTZIMYm/PIf5KM8pApkj4ZSh92NM42EsA=','Demo address','Nagpur','Demo area','440001',TRUE)
ON DUPLICATE KEY UPDATE email=email;
INSERT INTO admins (username,email,password,full_name,is_active)
VALUES ('demo-admin','admin@wqms.example','pbkdf2-sha256$600000$iYYjSzrTWVM1BDzbpVoFMg==$ZsvvftAYSY0dRe2lErAHeAjJPSFwVPzoJbEVtCpTBeA=','Demo Administrator',TRUE)
ON DUPLICATE KEY UPDATE email=email;
SELECT user_id,email,is_active FROM users WHERE email='user@wqms.example';
SELECT admin_id,email,is_active FROM admins WHERE email='admin@wqms.example';
