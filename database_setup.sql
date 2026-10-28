-- Database creation script
-- Run this script on MySQL server before starting the application
-- Usage: mysql -u root -p < database_setup.sql

-- Create database
CREATE DATABASE IF NOT EXISTS test_ia_base;
USE test_ia_base;

-- Example table (you can delete and create your own)
CREATE TABLE IF NOT EXISTS example_table (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Example data
INSERT INTO example_table (name, description) VALUES
('Example 1', 'This is the first example'),
('Example 2', 'This is the second example');

-- Roles table (must be created first - referenced by users)
CREATE TABLE IF NOT EXISTS roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Users table (references roles)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role_id INT,
    is_blocked BOOLEAN DEFAULT FALSE,
    must_change_password BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE SET NULL
);

-- Categories table
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL
);

-- Taxes table
CREATE TABLE IF NOT EXISTS taxes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    value DECIMAL(5,2) NOT NULL
);

-- Products table (references categories, taxes, and users)
CREATE TABLE IF NOT EXISTS products (
    sku INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category_id INT,
    price DECIMAL(10,2) NOT NULL,
    tax_id INT,
    created_by_user_id INT,
    product_type VARCHAR(50) DEFAULT 'GENERIC',
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    FOREIGN KEY (tax_id) REFERENCES taxes(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Attributes table - stores available product attributes
CREATE TABLE IF NOT EXISTS attributes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    data_type VARCHAR(20) NOT NULL DEFAULT 'STRING',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Product attributes junction table (many-to-many relationship)
-- Links products with their selected attributes and stores attribute values
CREATE TABLE IF NOT EXISTS product_attributes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_sku INT NOT NULL,
    attribute_id INT NOT NULL,
    attribute_value TEXT,
    FOREIGN KEY (product_sku) REFERENCES products(sku) ON DELETE CASCADE,
    FOREIGN KEY (attribute_id) REFERENCES attributes(id) ON DELETE CASCADE,
    UNIQUE KEY unique_product_attribute (product_sku, attribute_id)
);

-- Insert default roles
INSERT INTO roles (name) VALUES 
    ('administrator'),
    ('registered')
ON DUPLICATE KEY UPDATE name=name;

-- Note: Admin user is created automatically by the application on first run
-- Default admin: admin@ia_base.com / admin123 (must be changed on first login)

-- Example attributes (can be customized)
INSERT IGNORE INTO attributes (name, data_type, description) VALUES
('Processor', 'STRING', 'CPU model and specifications'),
('RAM', 'STRING', 'Memory size and type'),
('Storage', 'STRING', 'Storage capacity and type'),
('Screen Size', 'STRING', 'Display size in inches'),
('Battery Life', 'STRING', 'Battery capacity and estimated life'),
('Operating System', 'STRING', 'OS version and type'),
('Weight', 'STRING', 'Product weight'),
('Color', 'STRING', 'Product color');

-- Check data
SELECT * FROM example_table;

