-- MySQL 8.0; use a dedicated database for this SINGLE-USER demo.
CREATE DATABASE IF NOT EXISTS autorent CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE autorent;
CREATE TABLE IF NOT EXISTS cars (
  id INT PRIMARY KEY, plate VARCHAR(30) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL, seats INT NOT NULL, rate BIGINT NOT NULL,
  CHECK (seats BETWEEN 2 AND 16), CHECK (rate > 0)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS customers (
  id INT PRIMARY KEY, name VARCHAR(100) NOT NULL, phone VARCHAR(25) NOT NULL,
  license VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS rentals (
  id INT PRIMARY KEY, car_id INT NOT NULL, customer_id INT NOT NULL,
  start_date DATE NOT NULL, end_date DATE NOT NULL, rate BIGINT NOT NULL,
  deposit BIGINT NOT NULL, status ENUM('BOOKED','ACTIVE','RETURNED','CANCELLED') NOT NULL,
  actual_end DATE NULL, extra BIGINT NOT NULL DEFAULT 0,
  FOREIGN KEY (car_id) REFERENCES cars(id),
  FOREIGN KEY (customer_id) REFERENCES customers(id),
  CHECK (end_date > start_date), CHECK (rate > 0), CHECK (deposit >= 0), CHECK (extra >= 0)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS maintenance (
  id INT PRIMARY KEY, car_id INT NOT NULL, start_date DATE NOT NULL, end_date DATE NOT NULL,
  description VARCHAR(250) NOT NULL,
  status ENUM('PLANNED','IN_PROGRESS','DONE','CANCELLED') NOT NULL,
  FOREIGN KEY (car_id) REFERENCES cars(id), CHECK(end_date > start_date)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS app_meta (
  id INT PRIMARY KEY, initialized TINYINT NOT NULL CHECK(initialized=1)
) ENGINE=InnoDB;
