-- SnowLink: queries to run in MySQL Workbench for the CRUD screenshots.
-- Connection: Hostname 127.0.0.1, Port 3308, Username root (password from docker-compose.yml).
-- Do the step in the app first, then run the matching query here and take a screenshot.
USE snowlink;

-- 01 READ: all tables exist and hold the demo data
SHOW TABLES;
SELECT id, username, full_name, role, organization_id FROM user_account;

-- 02 CREATE: after submitting a new hazard report as "resident" in the app
SELECT id, request_type, status, sender_id, ward_id, address, issue_type, created_at
FROM work_request WHERE request_type = 'COMPLAINT' ORDER BY id DESC LIMIT 5;

-- 03 UPDATE: after the supervisor approves it (status APPROVED + a new WORK_ORDER row)
SELECT id, request_type, status, parent_id, priority, address, message
FROM work_request ORDER BY id DESC LIMIT 5;

-- 04 UPDATE across enterprises: after the dispatcher assigns a crew (vehicle now IN_SERVICE)
SELECT r.id, r.request_type, r.status, r.receiver_id, v.plate, v.status AS vehicle_status
FROM work_request r LEFT JOIN vehicle v ON v.id = r.vehicle_id ORDER BY r.id DESC LIMIT 5;

-- 05 The whole chain after the operator completes and the city verifies
SELECT c.id AS report, c.status AS report_status, o.id AS work_order, o.status AS order_status,
       a.id AS job, a.status AS job_status, a.response_note
FROM work_request c
JOIN work_request o ON o.parent_id = c.id AND o.request_type = 'WORK_ORDER'
LEFT JOIN work_request a ON a.parent_id = o.id AND a.request_type = 'CREW_ASSIGNMENT'
ORDER BY c.id DESC;

-- 06 CREATE / UPDATE / DELETE on the fleet: run after each step on the Fleet tab
SELECT * FROM vehicle ORDER BY id;

-- 07 DELETE: after a resident withdraws a SUBMITTED report (the row is gone)
SELECT id, status, address FROM work_request WHERE request_type = 'COMPLAINT' ORDER BY id;

-- 08 Salt restock (contractor -> city) after approve/reject
SELECT id, status, address AS depot, quantity_tonnes, needed_by, response_note
FROM work_request WHERE request_type = 'SALT_RESTOCK';
