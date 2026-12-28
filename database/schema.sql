-- Cơ sở dữ liệu AutoRent - Quản lý cho thuê ô tô tự lái (MySQL 8)
CREATE DATABASE IF NOT EXISTS autorent
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE autorent;

-- Bảng 1: Ô tô
CREATE TABLE IF NOT EXISTS cars (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plate VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    seats INT NOT NULL,
    rate BIGINT NOT NULL,
    CHECK (seats > 0),
    CHECK (rate > 0)
) ENGINE=InnoDB;

-- Bảng 2: Khách hàng
CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    license VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- Bảng 3: Hợp đồng thuê xe
CREATE TABLE IF NOT EXISTS rentals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    car_id INT NOT NULL,
    customer_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    deposit BIGINT NOT NULL DEFAULT 0,
    total BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (car_id) REFERENCES cars(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    CHECK (end_date > start_date),
    CHECK (deposit >= 0),
    CHECK (total >= 0)
) ENGINE=InnoDB;

-- Bảng 4: Lịch bảo dưỡng xe
CREATE TABLE IF NOT EXISTS maintenance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    car_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    description VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (car_id) REFERENCES cars(id),
    CHECK (end_date > start_date)
) ENGINE=InnoDB;

-- Dữ liệu mẫu cho bảng cars
INSERT INTO cars (plate, name, seats, rate) VALUES
    ('51A-123.45', 'Toyota Vios 2023', 5, 650000),
    ('51G-678.90', 'Honda City RS', 5, 700000),
    ('30H-246.80', 'Mazda CX-5', 5, 950000),
    ('51K-135.79', 'Mitsubishi Xpander', 7, 850000),
    ('43A-555.66', 'Ford Everest', 7, 1200000);

-- Dữ liệu mẫu cho bảng customers
INSERT INTO customers (name, phone, license) VALUES
    ('Nguyễn Văn An', '0901234567', '790123456789'),
    ('Trần Thị Bình', '0912345678', '790987654321'),
    ('Lê Minh Châu', '0987654321', '010456789123'),
    ('Phạm Quốc Dũng', '0933445566', '480321654987');

-- Dữ liệu mẫu cho bảng rentals (total = số ngày thuê x giá thuê của xe)
INSERT INTO rentals (car_id, customer_id, start_date, end_date, deposit, total, status) VALUES
    (1, 1, '2026-12-20', '2026-12-23', 500000, 1950000, 'Đã hoàn thành'),
    (2, 2, '2026-12-26', '2026-12-29', 700000, 2100000, 'Đang thuê'),
    (3, 3, '2026-12-27', '2026-12-30', 1000000, 2850000, 'Đang thuê');

-- Dữ liệu mẫu cho bảng maintenance
INSERT INTO maintenance (car_id, start_date, end_date, description, status) VALUES
    (4, '2026-12-27', '2026-12-28', 'Thay nhớt và lọc gió định kỳ', 'Đang bảo dưỡng'),
    (5, '2027-01-05', '2027-01-06', 'Kiểm tra hệ thống phanh và lốp', 'Đã lên lịch');
