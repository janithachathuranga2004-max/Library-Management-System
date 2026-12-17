CREATE DATABASE IF NOT EXISTS library_management;
USE library_management;

CREATE TABLE IF NOT EXISTS books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(120) NOT NULL,
    category VARCHAR(80),
    quantity INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS members (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(25),
    email VARCHAR(120)
);

CREATE TABLE IF NOT EXISTS borrow_records (
    record_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    issue_date DATE NOT NULL,
    return_date DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES books(book_id),
    CONSTRAINT fk_borrow_member FOREIGN KEY (member_id) REFERENCES members(member_id)
);

INSERT INTO books (title, author, category, quantity)
SELECT 'Java Programming', 'James Gosling', 'Programming', 5
WHERE NOT EXISTS (SELECT 1 FROM books WHERE title = 'Java Programming');

INSERT INTO members (full_name, phone, email)
SELECT 'Sample Member', '0771234567', 'sample@example.com'
WHERE NOT EXISTS (SELECT 1 FROM members WHERE email = 'sample@example.com');
