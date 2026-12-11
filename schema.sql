CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- 1. Books Table
CREATE TABLE IF NOT EXISTS books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(30) UNIQUE NOT NULL,
    total_copies INT NOT NULL CHECK (total_copies >= 0),
    available_copies INT NOT NULL CHECK (available_copies >= 0)
);

-- 2. Students Table
CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    department VARCHAR(80) NOT NULL,
    phone VARCHAR(15) NOT NULL
);

-- 3. Issued Books Table (Foreign Keys to books & students)
CREATE TABLE IF NOT EXISTS issued_books (
    issue_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    student_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE DEFAULT NULL,
    fine_amount DECIMAL(8, 2) DEFAULT 0.00,
    status ENUM('ISSUED', 'RETURNED') DEFAULT 'ISSUED',
    CONSTRAINT fk_book FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
    CONSTRAINT fk_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- Sample Seed Data
INSERT INTO books (title, author, isbn, total_copies, available_copies) VALUES
('Effective Java', 'Joshua Bloch', '978-0134685991', 5, 5),
('Head First Java', 'Kathy Sierra', '978-0596009205', 4, 4),
('Learning SQL', 'Alan Beaulieu', '978-0596520830', 3, 3);

INSERT INTO students (name, email, department, phone) VALUES
('Ajinkya Phadtare', 'ajinkya@example.com', 'Automation & Robotics', '9370695315'),
('Rahul Sharma', 'rahul@example.com', 'Computer Engineering', '9876543210');

-- Sample Reporting Query using JOIN
SELECT
    ib.issue_id,
    b.title AS book_title,
    s.name AS student_name,
    ib.issue_date,
    ib.due_date,
    ib.return_date,
    ib.fine_amount,
    ib.status
FROM issued_books ib
INNER JOIN books b ON ib.book_id = b.book_id
INNER JOIN students s ON ib.student_id = s.student_id
ORDER BY ib.issue_date DESC;
