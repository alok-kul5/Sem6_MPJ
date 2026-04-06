-- Smart Supply Procurement Optimizer Database Schema
-- Run this script in MySQL Workbench or command line

-- Create database
CREATE DATABASE IF NOT EXISTS procurement_db;
USE procurement_db;

-- Categories table
CREATE TABLE IF NOT EXISTS categories (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL UNIQUE
);

-- Suppliers table
CREATE TABLE IF NOT EXISTS suppliers (
    supplier_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    contact_email VARCHAR(150),
    phone VARCHAR(20)
);

-- Products table
CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    threshold INT NOT NULL DEFAULT 10,
    category_id INT,
    supplier_id INT,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id) ON DELETE SET NULL
);

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'STAFF') NOT NULL DEFAULT 'STAFF'
);

-- Sales table
CREATE TABLE IF NOT EXISTS sales (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    quantity_sold INT NOT NULL,
    sale_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    staff_name VARCHAR(100),
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- Alerts table
CREATE TABLE IF NOT EXISTS alerts (
    alert_id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    priority_level INT NOT NULL,
    status ENUM('ACTIVE', 'RESOLVED') NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- Insert sample categories
INSERT INTO categories (category_name) VALUES 
    ('Electronics'),
    ('Furniture'),
    ('Stationery'),
    ('Hardware'),
    ('Software');

-- Insert sample suppliers
INSERT INTO suppliers (name, contact_email, phone) VALUES 
    ('ABC Electronics', 'contact@abc.com', '9876543210'),
    ('XYZ Furniture Co.', 'sales@xyz.com', '9876543211'),
    ('Global Stationery', 'info@global.com', '9876543212'),
    ('Tech Suppliers Ltd.', 'support@techsup.com', '9876543213');

-- Insert sample products
INSERT INTO products (name, price, quantity, threshold, category_id, supplier_id) VALUES 
    ('Dell Laptop', 45000.00, 5, 10, 1, 1),
    ('HP Printer', 12000.00, 3, 8, 1, 1),
    ('Office Desk', 8500.00, 15, 5, 2, 2),
    ('A4 Paper Ream', 250.00, 100, 50, 3, 3),
    ('Wireless Mouse', 450.00, 25, 20, 1, 1),
    ('Office Chair', 5500.00, 8, 10, 2, 2),
    ('USB Flash Drive', 600.00, 40, 30, 1, 4),
    ('Whiteboard Markers', 120.00, 60, 40, 3, 3);

-- Insert default users (passwords are hashed using simple algorithm)
-- Admin: admin/admin123
-- Staff: staff/staff123
INSERT INTO users (username, password_hash, role) VALUES 
    ('admin', 'admin123', 'ADMIN'),
    ('staff', 'staff123', 'STAFF');

-- Insert some sample sales
INSERT INTO sales (product_id, quantity_sold, staff_name) VALUES 
    (1, 2, 'staff'),
    (4, 10, 'staff'),
    (5, 5, 'staff');

-- Generate alerts for low-stock products
INSERT INTO alerts (product_id, priority_level, status)
SELECT 
    product_id,
    CASE 
        WHEN quantity = 0 THEN 1
        WHEN quantity <= threshold/2 THEN 2
        ELSE 3
    END as priority_level,
    'ACTIVE'
FROM products
WHERE quantity <= threshold;

-- Display summary
SELECT 'Database setup complete!' as Status;
SELECT COUNT(*) as 'Total Products' FROM products;
SELECT COUNT(*) as 'Total Categories' FROM categories;
SELECT COUNT(*) as 'Total Suppliers' FROM suppliers;
SELECT COUNT(*) as 'Active Alerts' FROM alerts WHERE status = 'ACTIVE';
