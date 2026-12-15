-- ============================================================
-- Internship Management System - Database Schema & Seed Data
-- Database: internship_tracker
-- ============================================================

CREATE DATABASE IF NOT EXISTS internship_tracker;
USE internship_tracker;

-- 1. Admins Table
CREATE TABLE IF NOT EXISTS admins (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100)
);

-- Default Admin Account (username: admin, password: admin123)
INSERT INTO admins (username, password, full_name)
SELECT 'admin', 'admin123', 'System Administrator'
WHERE NOT EXISTS (SELECT 1 FROM admins WHERE username = 'admin');

-- 2. Companies Table
CREATE TABLE IF NOT EXISTS companies (
    company_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    domain VARCHAR(100),
    location VARCHAR(100),
    contact VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample Companies
INSERT INTO companies (name, email, password, domain, location, contact)
SELECT 'Google Cloud', 'careers@google.com', 'google123', 'Cloud & AI', 'Bangalore, India', '+91 9876543210'
WHERE NOT EXISTS (SELECT 1 FROM companies WHERE email = 'careers@google.com');

INSERT INTO companies (name, email, password, domain, location, contact)
SELECT 'TCS Innovations', 'hr@tcs.com', 'tcs123', 'Software Engineering', 'Mumbai, India', '+91 9876543211'
WHERE NOT EXISTS (SELECT 1 FROM companies WHERE email = 'hr@tcs.com');

INSERT INTO companies (name, email, password, domain, location, contact)
SELECT 'Microsoft India', 'internships@microsoft.com', 'ms123', 'Software & AI', 'Hyderabad, India', '+91 9876543212'
WHERE NOT EXISTS (SELECT 1 FROM companies WHERE email = 'internships@microsoft.com');

-- 3. Students Table
CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    phone VARCHAR(30),
    college VARCHAR(150),
    domain VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample Student
INSERT INTO students (full_name, email, password, phone, college, domain)
SELECT 'Aarush Sharma', 'aarush@example.com', 'aarush123', '+91 8950359598', 'Chitkara University', 'Java & Web Development'
WHERE NOT EXISTS (SELECT 1 FROM students WHERE email = 'aarush@example.com');

-- 4. Internships Table
CREATE TABLE IF NOT EXISTS internships (
    internship_id INT PRIMARY KEY AUTO_INCREMENT,
    company_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    domain VARCHAR(100) NOT NULL,
    description TEXT,
    stipend VARCHAR(50),
    duration VARCHAR(50),
    vacancies INT DEFAULT 1,
    status VARCHAR(20) DEFAULT 'Open',
    posted_date DATE,
    FOREIGN KEY (company_id) REFERENCES companies(company_id) ON DELETE CASCADE
);

-- Sample Internships
INSERT INTO internships (company_id, title, domain, description, stipend, duration, vacancies, status, posted_date)
SELECT 1, 'Cloud Solutions Intern', 'Cloud & AI', 'Hands-on project work with Google Cloud Platform and Kubernetes.', 'Rs. 35,000 / mo', '6 Months', 3, 'Open', CURDATE()
WHERE NOT EXISTS (SELECT 1 FROM internships WHERE title = 'Cloud Solutions Intern');

INSERT INTO internships (company_id, title, domain, description, stipend, duration, vacancies, status, posted_date)
SELECT 2, 'Java Full Stack Developer', 'Software Engineering', 'Build microservices with Spring Boot, MySQL, and React frontend.', 'Rs. 20,000 / mo', '3 Months', 5, 'Open', CURDATE()
WHERE NOT EXISTS (SELECT 1 FROM internships WHERE title = 'Java Full Stack Developer');

INSERT INTO internships (company_id, title, domain, description, stipend, duration, vacancies, status, posted_date)
SELECT 3, 'AI Research Intern', 'Machine Learning', 'Develop generative AI prototypes and fine-tune language models.', 'Rs. 40,000 / mo', '6 Months', 2, 'Open', CURDATE()
WHERE NOT EXISTS (SELECT 1 FROM internships WHERE title = 'AI Research Intern');

-- 5. Applications Table
CREATE TABLE IF NOT EXISTS applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    internship_id INT NOT NULL,
    status VARCHAR(30) DEFAULT 'Pending',
    applied_date DATE,
    remarks VARCHAR(255),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (internship_id) REFERENCES internships(internship_id) ON DELETE CASCADE
);

-- Sample Application
INSERT INTO applications (student_id, internship_id, status, applied_date)
SELECT 1, 1, 'Pending', CURDATE()
WHERE NOT EXISTS (SELECT 1 FROM applications WHERE student_id = 1 AND internship_id = 1);
