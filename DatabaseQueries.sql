-- =====================================================================
-- SnowLink - Winter Snow-Clearing Dispatch
-- MySQL 8 schema and the CRUD queries the application runs (JDBC).
-- The app creates these tables and the demo data automatically on its
-- first run (dao/DatabaseConnector.java + dao/DataSeeder.java).
-- Author: Sai Vardhan Simha Kavuri
-- =====================================================================

CREATE DATABASE IF NOT EXISTS snowlink;
USE snowlink;

-- ---------------------------------------------------------------- schema
CREATE TABLE IF NOT EXISTS enterprise (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL                 -- CITY_WORKS | CONTRACTOR
);

CREATE TABLE IF NOT EXISTS organization (
    id INT AUTO_INCREMENT PRIMARY KEY,
    enterprise_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
);

CREATE TABLE IF NOT EXISTS ward (
    id INT PRIMARY KEY,
    name VARCHAR(60) NOT NULL
);

CREATE TABLE IF NOT EXISTS user_account (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(20) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,          -- SHA-256, never plain text
    full_name VARCHAR(60) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(12) NOT NULL,
    role VARCHAR(20) NOT NULL,                -- RESIDENT | CITY_SUPERVISOR | DISPATCHER | PLOW_OPERATOR
    organization_id INT NOT NULL,
    ward_id INT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organization_id) REFERENCES organization(id),
    FOREIGN KEY (ward_id) REFERENCES ward(id)
);

CREATE TABLE IF NOT EXISTS vehicle (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plate VARCHAR(10) NOT NULL UNIQUE,
    vehicle_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,              -- AVAILABLE | IN_SERVICE | MAINTENANCE
    enterprise_id INT NOT NULL,
    FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
);

-- All four work requests share one table (single-table inheritance).
CREATE TABLE IF NOT EXISTS work_request (
    id INT AUTO_INCREMENT PRIMARY KEY,
    request_type VARCHAR(20) NOT NULL,        -- COMPLAINT | WORK_ORDER | CREW_ASSIGNMENT | SALT_RESTOCK
    status VARCHAR(20) NOT NULL,
    sender_id INT NOT NULL,
    receiver_id INT NULL,
    receiver_org_id INT NOT NULL,
    parent_id INT NULL,                       -- report -> work order -> crew assignment
    ward_id INT NULL,
    address VARCHAR(150) NULL,                -- street address, or salt depot
    issue_type VARCHAR(40) NULL,
    priority VARCHAR(10) NULL,
    vehicle_id INT NULL,
    quantity_tonnes INT NULL,
    needed_by DATE NULL,
    message VARCHAR(500) NULL,
    response_note VARCHAR(500) NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    resolved_at DATETIME NULL,
    FOREIGN KEY (sender_id) REFERENCES user_account(id),
    FOREIGN KEY (receiver_id) REFERENCES user_account(id),
    FOREIGN KEY (receiver_org_id) REFERENCES organization(id),
    FOREIGN KEY (parent_id) REFERENCES work_request(id),
    FOREIGN KEY (ward_id) REFERENCES ward(id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicle(id) ON DELETE SET NULL
);

-- ---------------------------------------------------------------- READ
SELECT * FROM enterprise;
SELECT o.id, o.name AS organization, e.name AS enterprise FROM organization o JOIN enterprise e ON e.id = o.enterprise_id;
SELECT id, username, full_name, email, phone, role FROM user_account ORDER BY role, full_name;
SELECT * FROM vehicle ORDER BY plate;

-- Hazard reports with the resident and ward (City Supervisor > Hazard Reports)
SELECT r.id, s.full_name AS resident, w.name AS ward, r.address, r.issue_type, r.priority, r.status, r.created_at
FROM work_request r
JOIN user_account s ON s.id = r.sender_id
LEFT JOIN ward w ON w.id = r.ward_id
WHERE r.request_type = 'COMPLAINT'
ORDER BY r.id DESC;

-- The full chain of one report: report -> work order -> crew assignment
SELECT c.id AS report, c.status AS report_status,
       o.id AS work_order, o.status AS order_status,
       a.id AS assignment, op.full_name AS operator, v.plate, a.status AS job_status
FROM work_request c
LEFT JOIN work_request o ON o.parent_id = c.id AND o.request_type = 'WORK_ORDER'
LEFT JOIN work_request a ON a.parent_id = o.id AND a.request_type = 'CREW_ASSIGNMENT'
LEFT JOIN user_account op ON op.id = a.receiver_id
LEFT JOIN vehicle v ON v.id = a.vehicle_id
WHERE c.request_type = 'COMPLAINT'
ORDER BY c.id;

-- Dashboard: reports per ward
SELECT CONCAT(LPAD(w.id, 2, '0'), ' ', w.name) AS ward, COUNT(*) AS reports
FROM work_request r JOIN ward w ON w.id = r.ward_id
WHERE r.request_type = 'COMPLAINT'
GROUP BY ward ORDER BY reports DESC;

-- ---------------------------------------------------------------- CREATE
-- Resident submits a hazard report (WORK REQUEST 1)
INSERT INTO work_request (request_type, status, sender_id, receiver_org_id, ward_id, address, issue_type, priority, message)
VALUES ('COMPLAINT', 'SUBMITTED', 1, 2, 12, 'Yonge St & Chaplin Cres', 'Blocked bus stop', 'MEDIUM',
        'Bus stop pad buried under a snow bank.');

-- Dispatcher adds a vehicle
INSERT INTO vehicle (plate, vehicle_type, status, enterprise_id) VALUES ('FL-104', 'Sidewalk Plow', 'AVAILABLE', 2);

-- ---------------------------------------------------------------- UPDATE
-- City supervisor approves a report and sets its priority
UPDATE work_request SET status = 'APPROVED', priority = 'HIGH', receiver_id = 4,
       response_note = 'Work order sent to contractor.' WHERE id = 7 AND status = 'SUBMITTED';

-- Plow operator completes a job
UPDATE work_request SET status = 'COMPLETED', response_note = 'Cleared and salted.', resolved_at = NOW()
WHERE id = 15 AND request_type = 'CREW_ASSIGNMENT';

-- Dispatcher puts a vehicle into maintenance
UPDATE vehicle SET status = 'MAINTENANCE' WHERE plate = 'FL-104';

-- ---------------------------------------------------------------- DELETE
-- Resident withdraws a report the city has not acted on yet
DELETE FROM work_request WHERE id = 8 AND request_type = 'COMPLAINT' AND status = 'SUBMITTED';

-- Dispatcher removes a vehicle from the fleet
DELETE FROM vehicle WHERE plate = 'FL-104';
