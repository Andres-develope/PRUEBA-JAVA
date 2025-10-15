-- LibroNova Library Management System Database
-- Execute this script in DBeaver to create the database structure

CREATE DATABASE IF NOT EXISTS libronova;
USE libronova;

-- Drop tables if they exist
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'ASSISTANT') NOT NULL DEFAULT 'ASSISTANT',
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE members (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    reference_price DECIMAL(10,2),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE loans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    book_id INT NOT NULL,
    loan_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE NULL,
    fine DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status ENUM('ACTIVE', 'RETURNED', 'OVERDUE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(id),
    FOREIGN KEY (member_id) REFERENCES members(id)
);

-- Insert default users
INSERT INTO users (username, password, role, status) VALUES
('admin', 'admin123', 'ADMIN', 'ACTIVE'),
('assistant', 'assist123', 'ASSISTANT', 'ACTIVE');

-- Insert sample books
INSERT INTO books (isbn, title, author, category, total_copies, available_copies, reference_price, is_active) VALUES
('978-0134685991', 'Effective Java', 'Joshua Bloch', 'Programming', 2, 2, 120.00, TRUE),
('978-0132350884', 'Clean Code', 'Robert Martin', 'Programming', 2, 2, 100.00, TRUE),
('978-0596009205', 'Design Patterns', 'Eric Freeman', 'Programming', 1, 1, 80.00, TRUE);

-- Insert sample members
INSERT INTO members (name, email, status) VALUES
('Juan Perez', 'juan.perez@email.com', 'ACTIVE'),
('Maria Rodriguez', 'maria.rodriguez@email.com', 'ACTIVE');