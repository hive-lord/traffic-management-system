CREATE DATABASE IF NOT EXISTS traffic_management;
USE traffic_management;

CREATE TABLE IF NOT EXISTS violations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_number VARCHAR(30) NOT NULL,
    driver_name VARCHAR(100) NOT NULL,
    violation VARCHAR(150) NOT NULL,
    fine_amount DECIMAL(10, 2) NOT NULL,
    payment_status VARCHAR(10) NOT NULL
);

CREATE TABLE IF NOT EXISTS signals (
    id INT PRIMARY KEY AUTO_INCREMENT,
    intersection_name VARCHAR(100) NOT NULL,
    red_seconds INT NOT NULL,
    yellow_seconds INT NOT NULL,
    green_seconds INT NOT NULL
);
