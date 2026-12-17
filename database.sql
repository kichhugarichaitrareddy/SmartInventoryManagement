
-- Smart Inventory and Stock Management System
-- Database Setup File

CREATE DATABASE IF NOT EXISTS inventory_management;

USE inventory_management;

-- 1. Products Table

CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    quantity INT NOT NULL,
    purchase_price DECIMAL(10,2),
    selling_price DECIMAL(10,2)
);

-- 2. Sales Table

CREATE TABLE IF NOT EXISTS sales (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT,
    quantity_sold INT,
    total_amount DECIMAL(10,2),
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id)
        REFERENCES products(product_id)
);

-- Sample Product Records

INSERT INTO products
(product_id, product_name, category, quantity, purchase_price, selling_price)
VALUES
(101, 'Rice', 'Groceries', 500, 45.00, 55.00),
(102, 'Milk', 'Dairy', 50, 25.00, 35.00),
(103, 'Notebooks', 'Stationery', 8, 28.00, 35.00);

-- Sample Sales Records

INSERT INTO sales
(sale_id, product_id, quantity_sold, total_amount)
VALUES
(1, 101, 20, 1100.00),
(2, 101, 40, 2200.00);
