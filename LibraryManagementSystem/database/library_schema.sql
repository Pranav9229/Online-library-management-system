CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- Books table
CREATE TABLE IF NOT EXISTS books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(100) NOT NULL,
    genre VARCHAR(50),
    publication_year INT,
    total_copies INT DEFAULT 1,
    available_copies INT DEFAULT 1,
    price DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Members table
CREATE TABLE IF NOT EXISTS members (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    membership_id VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    is_premium BOOLEAN DEFAULT FALSE,
    registration_date DATE DEFAULT (CURRENT_DATE),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Loans table
CREATE TABLE IF NOT EXISTS loans (
    loan_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    loan_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE NULL,
    fine_amount DECIMAL(10,2) DEFAULT 0.00,
    status ENUM('ACTIVE', 'RETURNED', 'OVERDUE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
    FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE CASCADE
);

-- Insert sample data
INSERT INTO books (isbn, title, author, genre, publication_year, total_copies, available_copies, price) VALUES
('978-0134685991', 'Effective Java', 'Joshua Bloch', 'Programming', 2018, 5, 5, 49.99),
('978-0201633610', 'Design Patterns', 'Erich Gamma', 'Software Engineering', 1994, 3, 3, 59.99),
('978-0321356680', 'Java Concurrency in Practice', 'Brian Goetz', 'Programming', 2006, 4, 4, 54.99),
('978-0596007126', 'Head First Design Patterns', 'Eric Freeman', 'Software Engineering', 2004, 6, 6, 44.99);

INSERT INTO members (membership_id, name, email, phone, address, is_premium) VALUES
('MEM001', 'John Smith', 'john.smith@email.com', '555-0101', '123 Main St, City', TRUE),
('MEM002', 'Alice Johnson', 'alice.johnson@email.com', '555-0102', '456 Oak Ave, Town', FALSE),
('MEM003', 'Bob Wilson', 'bob.wilson@email.com', '555-0103', '789 Pine Rd, Village', TRUE);