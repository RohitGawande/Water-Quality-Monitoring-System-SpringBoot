# Run in PowerShell from the V4 project root. Keep real passwords out of source control.
$env:DB_URL = 'jdbc:mysql://localhost:3306/wqms_v4_demo?serverTimezone=UTC'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = Read-Host 'Enter your MySQL account password'
$env:PORT = '8080'
# Maven must be installed. Stop V3 before starting V4.
mvn spring-boot:run
