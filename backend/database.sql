CREATE DATABASE IF NOT EXISTS king_laundry;
USE king_laundry;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    weight DOUBLE NOT NULL,
    total_price DOUBLE NOT NULL,
    status VARCHAR(20) DEFAULT 'Diterima',
    entry_date VARCHAR(20),
    estimated_date VARCHAR(20),
    is_paid TINYINT(1) DEFAULT 0
);
