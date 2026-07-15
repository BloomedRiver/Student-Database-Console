-- Student Database Schema
-- This script creates the students table with proper constraints and indexes

CREATE DATABASE IF NOT EXISTS students;
USE students;

DROP TABLE IF EXISTS students;

CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(15) NOT NULL,
    date_of_birth DATE NOT NULL,
    address TEXT,
    department VARCHAR(50) NOT NULL,
    gpa DECIMAL(3,2) NOT NULL CHECK (gpa >= 0.0 AND gpa <= 4.0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_students_email ON students(email);
CREATE INDEX idx_students_department ON students(department);
CREATE INDEX idx_students_name ON students(last_name, first_name);

-- Insert sample data
INSERT INTO students (first_name, last_name, email, phone_number, date_of_birth, address, department, gpa) VALUES
('John', 'Doe', 'john.doe@email.com', '1234567890', '2000-01-15', '123 Main St, City, State', 'Computer Science', 3.75),
('Jane', 'Smith', 'jane.smith@email.com', '0987654321', '1999-05-22', '456 Oak Ave, City, State', 'Mathematics', 3.92),
('Mike', 'Johnson', 'mike.johnson@email.com', '5555555555', '2001-03-10', '789 Pine Rd, City, State', 'Physics', 3.68),
('Sarah', 'Wilson', 'sarah.wilson@email.com', '1111111111', '2000-11-08', '321 Elm St, City, State', 'Computer Science', 3.85),
('David', 'Brown', 'david.brown@email.com', '2222222222', '1999-09-14', '654 Maple Dr, City, State', 'Biology', 3.45);

COMMIT;

