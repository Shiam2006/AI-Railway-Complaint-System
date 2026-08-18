-- ============================================================
-- AI Railway Complaint Classification & Management System Schema
-- Database: MySQL (railway_complaint_db)
-- ============================================================

CREATE DATABASE IF NOT EXISTS railway_complaint_db;
USE railway_complaint_db;

-- Drop tables if they exist
DROP TABLE IF EXISTS complaint_status_history;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS complaints;
DROP TABLE IF EXISTS users;

-- ------------------------------------------------------------
-- Table: users
-- Roles: ROLE_PASSENGER, ROLE_ADMIN
-- ------------------------------------------------------------
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_PASSENGER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Table: complaints
-- Category: COACH_PROBLEM, CATERING, CLEANLINESS, TRAIN_DELAY, TICKET_ISSUE, OTHER
-- Priority: HIGH, MEDIUM, LOW
-- Status: SUBMITTED, UNDER_REVIEW, IN_PROGRESS, RESOLVED, REJECTED
-- ------------------------------------------------------------
CREATE TABLE complaints (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tracking_number VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    train_number VARCHAR(20),
    train_name VARCHAR(100),
    pnr_number VARCHAR(20),
    journey_date VARCHAR(30),
    coach_number VARCHAR(20),
    seat_number VARCHAR(20),
    
    -- AI Generated Attributes
    category VARCHAR(50) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    department VARCHAR(100) NOT NULL,
    confidence_score DOUBLE DEFAULT 0.0,

    -- Operational Attributes
    status VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED',
    assigned_department VARCHAR(100),
    admin_remark TEXT,
    
    -- Foreign Keys & Audit
    passenger_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_complaint_passenger FOREIGN KEY (passenger_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Table: complaint_status_history
-- ------------------------------------------------------------
CREATE TABLE complaint_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id BIGINT NOT NULL,
    old_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    changed_by VARCHAR(100),
    remark TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_history_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Table: notifications
-- ------------------------------------------------------------
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    complaint_id BIGINT,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_notification_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Indexes for Performance
-- ------------------------------------------------------------
CREATE INDEX idx_complaint_status ON complaints(status);
CREATE INDEX idx_complaint_category ON complaints(category);
CREATE INDEX idx_complaint_priority ON complaints(priority);
CREATE INDEX idx_complaint_passenger ON complaints(passenger_id);
CREATE INDEX idx_notification_user ON notifications(user_id);
CREATE INDEX idx_history_complaint ON complaint_status_history(complaint_id);

-- ------------------------------------------------------------
-- Sample Initial Data (BCrypt passwords for admin123 and passenger123)
-- ------------------------------------------------------------
INSERT INTO users (full_name, email, password, phone_number, role) 
VALUES 
('System Admin', 'admin@railway.gov.in', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiyB.a', '9876543210', 'ROLE_ADMIN'),
('Rajesh Kumar', 'passenger@example.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiyB.a', '9123456789', 'ROLE_PASSENGER');

INSERT INTO complaints (tracking_number, title, description, train_number, train_name, pnr_number, journey_date, coach_number, seat_number, category, priority, department, confidence_score, status, assigned_department, passenger_id)
VALUES 
('RC-2026-000001', 'AC cooling failed in Coach B2', 'The AC unit in coach B2 has stopped functioning since afternoon. Temperature inside is extremely hot.', '12951', 'Mumbai Rajdhani Express', '2415896321', '2026-08-15', 'B2', '34', 'COACH_PROBLEM', 'HIGH', 'Coach Maintenance', 0.95, 'SUBMITTED', 'Coach Maintenance', 2),
('RC-2026-000002', 'Cold and stale food served in Rajdhani', 'Dinner served in coach A1 was stale and cold. Quality of catering has degraded significantly.', '12431', 'Trivandrum Rajdhani', '8529631470', '2026-08-14', 'A1', '12', 'CATERING', 'MEDIUM', 'Catering Services', 0.89, 'IN_PROGRESS', 'Catering Services', 2),
('RC-2026-000003', 'Unclean washroom in Sleeper Coach S4', 'Washroom is filthy and tap water is exhausted in coach S4.', '12626', 'Kerala Express', '9632587410', '2026-08-13', 'S4', '55', 'CLEANLINESS', 'HIGH', 'Housekeeping', 0.96, 'RESOLVED', 'Housekeeping', 2);

INSERT INTO complaint_status_history (complaint_id, old_status, new_status, changed_by, remark)
VALUES
(1, NULL, 'SUBMITTED', 'passenger@example.com', 'Complaint lodged successfully.'),
(2, 'SUBMITTED', 'IN_PROGRESS', 'admin@railway.gov.in', 'Dispatched to IRCTC catering supervisor.'),
(3, 'SUBMITTED', 'IN_PROGRESS', 'admin@railway.gov.in', 'Dispatched to OBHS team.'),
(3, 'IN_PROGRESS', 'RESOLVED', 'admin@railway.gov.in', 'Washroom cleaned and water refilled at next junction station.');

INSERT INTO notifications (user_id, complaint_id, title, message, is_read)
VALUES
(2, 1, 'Complaint Registered', 'Your complaint RC-2026-000001 has been successfully submitted.', FALSE),
(1, 1, 'New Complaint Received', 'New complaint RC-2026-000001 received.', FALSE),
(2, 2, 'Complaint Status Updated', 'Complaint RC-2026-000002 status changed to IN_PROGRESS.', FALSE),
(2, 3, 'Complaint Resolved', 'Complaint RC-2026-000003 has been resolved.', TRUE);
