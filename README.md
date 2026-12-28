# AutoRent — Quản lý cho thuê ô tô tự lái (Java Swing + JDBC)

Ứng dụng desktop đơn giản dùng **Java 21**, **Java Swing**, **JDBC thuần** và **MySQL 8**. Không dùng Maven, Spring, Hibernate hay thư viện giao diện ngoài.

## 1. Cấu trúc thư mục

```text
AutoRentJava/
├── database/
│   └── schema.sql                # Tạo database autorent, 4 bảng và dữ liệu mẫu
├── lib/                          # Đặt file mysql-connector-j-x.x.x.jar vào đây
├── src/vn/autorent/
│   ├── App.java                  # Hàm main khởi chạy ứng dụng
│   ├── model/                    # 4 lớp thực thể: Car, Customer, Rental, Maintenance
│   ├── dao/                      # 4 lớp DAO chứa toàn bộ SQL (PreparedStatement)
│   ├── ui/                       # MainFrame và 4 panel CRUD
│   └── util/
│       └── DBConnection.java     # Cấu hình kết nối MySQL và chuyển mã lỗi SQL
├── build.bat                     # Biên dịch trên Windows
├── run.bat                       # Chạy chương trình trên Windows
└── README.md
```

## 2. Cơ sở dữ liệu (`autorent`)

Gồm 4 bảng có `id` tự tăng (`AUTO_INCREMENT`), khóa ngoại liên kết và `UNIQUE` cho `plate`, `license`:
- `cars(id, plate, name, seats, rate)`
- `customers(id, name, phone, license)`
- `rentals(id, car_id, customer_id, start_date, end_date, deposit, total, status)`
- `maintenance(id, car_id, start_date, end_date, description, status)`

Mỗi thao tác thêm/sửa/xóa trong tầng `dao/` đều dùng `PreparedStatement`, `try-with-resources` và tác động đúng 1 dòng (`INSERT`, `UPDATE ... WHERE id = ?`, `DELETE FROM ... WHERE id = ?`).

## 3. Hướng dẫn cài đặt và chạy trên Windows

### Bước 1: Cài JDK 21 và MySQL 8
1. Cài **JDK 21** (ví dụ Eclipse Temurin 21) và thêm vào biến môi trường `PATH`.
   Kiểm tra bằng CMD:
   ```bat
   java -version
   javac -version
   ```
2. Cài **MySQL Community Server 8.0** (có thể cài kèm **MySQL Workbench**).
   Ghi nhớ mật khẩu tài khoản `root` đã đặt khi cài đặt.
3. Đảm bảo dịch vụ MySQL đang chạy (`Services` -> `MySQL80` -> `Running`).

### Bước 2: Tạo database và dữ liệu mẫu
Mở **MySQL Workbench**, mở file `database/schema.sql` rồi bấm nút tia sét (**Execute**) để chạy toàn bộ script.

Hoặc chạy bằng CMD:
```bat
mysql -u root -p < database\schema.sql
```
*(Chỉ chạy phần `INSERT` một lần khi database mới tạo; nếu chạy lại trên dữ liệu đã có sẽ báo trùng biển số/GPLX.)*

### Bước 3: Thêm MySQL Connector/J vào `lib/`
1. Tải **MySQL Connector/J** (bản *Platform Independent*, file `.zip`) từ https://dev.mysql.com/downloads/connector/j/
2. Giải nén và copy file `mysql-connector-j-8.x.x.jar` (hoặc `9.x.x.jar`) vào thư mục `lib/`.

### Bước 4: Sửa mật khẩu kết nối MySQL
Mở file `src/vn/autorent/util/DBConnection.java` và sửa giá trị `PASSWORD` (hoặc `USER`, `URL` nếu khác mặc định):

```java
private static final String USER = "root";
private static final String PASSWORD = "mat_khau_mysql_cua_ban";
```

### Bước 5: Biên dịch và chạy chương trình
Cách 1 (dùng file `.bat` — khuyến nghị):
- Nhấp đúp `run.bat` (script sẽ **luôn xóa `out/` cũ và biên dịch lại mã mới** trước khi mở ứng dụng).
- Nếu chỉ muốn kiểm tra biên dịch, nhấp đúp `build.bat`.

Cách 2 (chạy bằng lệnh trong CMD tại thư mục dự án):
```bat
rmdir /s /q out
mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src\vn\autorent\App.java src\vn\autorent\model\*.java src\vn\autorent\util\*.java src\vn\autorent\dao\*.java src\vn\autorent\ui\*.java
java -cp "out;lib/*" vn.autorent.App
```

> **Lưu ý nếu chạy bằng nút Run trong VS Code:** Sau khi cập nhật cấu trúc dự án, nhấn `Ctrl+Shift+P` → chọn **`Java: Clean Java Language Server Workspace`** → **Restart and delete** để VS Code xóa bộ `.class` cũ trong cache và nạp lại mã mới từ `src/`.

## 4. Chức năng giao diện

Cửa sổ chính có 4 tab: **Ô tô**, **Khách hàng**, **Hợp đồng thuê**, **Bảo dưỡng**.
- Mỗi tab có bảng `JTable`, form nhập liệu, nút **Thêm**, **Sửa**, **Xóa**, **Làm mới** và ô **Tìm kiếm**.
- Bấm vào một dòng trong bảng để đưa dữ liệu lên ô nhập liệu.
- Tab **Hợp đồng thuê** và **Bảo dưỡng** chọn xe / khách hàng bằng `JComboBox` (tự làm mới khi chuyển tab).
- Ở tab **Hợp đồng thuê**, **Tổng tiền** tự tính theo công thức: `số ngày thuê × giá thuê/ngày của xe`.
- Ngày nhập theo định dạng `yyyy-MM-dd` (ví dụ `2026-12-27`), ngày kết thúc phải sau ngày bắt đầu.
- Hỏi xác nhận trước khi xóa; nếu dữ liệu đang được bảng khác tham chiếu (khóa ngoại) hoặc trùng biển số/GPLX sẽ hiện thông báo tiếng Việt rõ ràng.
