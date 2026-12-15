-- Optional example complaint. Run after schema.sql.
USE wqms_v4_demo;
INSERT INTO complaints (user_id, title, issue_type, description, water_source, location_area, full_address, pincode, issue_date, severity, status)
SELECT user_id, 'Demo: muddy water supply', 'Muddy Water', 'Example complaint for local training.', 'Tap Water', 'Demo area', 'Demo address', '440001', CURRENT_DATE, 'Medium', 'Pending'
FROM users WHERE email = 'user@wqms.example'
AND NOT EXISTS (SELECT 1 FROM complaints WHERE title = 'Demo: muddy water supply');
