-- ============================================================
-- Student Feedback Collection System - MySQL Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_feedback_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE student_feedback_db;

-- Optional admins table for login authentication (with seeded default admin)
CREATE TABLE IF NOT EXISTS admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 1. Feedback Forms Table
CREATE TABLE IF NOT EXISTS feedback_forms (
    form_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    course_code VARCHAR(30) NOT NULL,
    department VARCHAR(100) NOT NULL,
    semester VARCHAR(30) NOT NULL,
    description TEXT,
    form_link VARCHAR(150) UNIQUE,
    status ENUM('ACTIVE', 'INACTIVE', 'CLOSED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_forms_title (title),
    INDEX idx_forms_course (course_code),
    INDEX idx_forms_status (status)
) ENGINE=InnoDB;

-- 2. Questions Table (FK -> feedback_forms.form_id)
CREATE TABLE IF NOT EXISTS questions (
    question_id INT AUTO_INCREMENT PRIMARY KEY,
    form_id INT NOT NULL,
    question_text VARCHAR(500) NOT NULL,
    question_type ENUM('RATING', 'TEXT', 'YES_NO') NOT NULL DEFAULT 'RATING',
    display_order INT NOT NULL DEFAULT 1,
    is_required BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_questions_form
        FOREIGN KEY (form_id) REFERENCES feedback_forms(form_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    INDEX idx_questions_form (form_id),
    INDEX idx_questions_order (form_id, display_order)
) ENGINE=InnoDB;

-- 3. Responses Table (FK -> feedback_forms.form_id, FK -> questions.question_id)
CREATE TABLE IF NOT EXISTS responses (
    response_id INT AUTO_INCREMENT PRIMARY KEY,
    form_id INT NOT NULL,
    question_id INT NOT NULL,
    student_id VARCHAR(40) NOT NULL,
    student_name VARCHAR(120) NOT NULL,
    student_email VARCHAR(120),
    student_semester VARCHAR(30) NULL,
    rating_value INT NULL,
    answer_text TEXT NOT NULL,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_responses_form
        FOREIGN KEY (form_id) REFERENCES feedback_forms(form_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_responses_question
        FOREIGN KEY (question_id) REFERENCES questions(question_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    INDEX idx_responses_form (form_id),
    INDEX idx_responses_question (question_id),
    INDEX idx_responses_student (student_id)
) ENGINE=InnoDB;

-- Seed default admin account (password: admin123 stored as SHA-256 hex)
INSERT INTO admins (username, password_hash, full_name, role)
VALUES (
    'admin',
    SHA2('admin123', 256),
    'System Administrator',
    'ADMIN'
)
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);
