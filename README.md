# AutoRent — Phần mềm quản lý cho thuê ô tô tự lái bằng Java

Bản đồ án desktop tiếng Việt, chạy đơn người dùng; JDK/JRE 21. Bản mặc định không cần Internet, IDE hay MySQL.

## 1. Cách chạy trên Windows
1. Cài **JDK 21** (không chỉ Java 8); kiểm tra bằng `java -version` trong CMD. Kiểm tra PATH nếu lệnh không nhận.
2. Giải nén **toàn bộ** ZIP vào một thư mục có quyền ghi.
3. Mở thư mục AutoRentJava, nhấp đúp `run.bat` hoặc mở CMD tại thư mục đó và chạy `java -jar dist\AutoRent.jar`.
4. Đăng nhập: `admin / admin123` (quản trị); `staff / staff123` (nhân viên).
5. Lần đầu chạy, chương trình tự tạo dữ liệu giả lập theo ngày hiện tại. Dữ liệu được lưu ở `data/autorent.tsv`. Sao lưu tệp khi đóng ứng dụng; đổi tên tệp khi ứng dụng đã đóng nếu muốn tạo bộ demo mới.

Linux/macOS có desktop: `sh run.sh`. Không chạy hai phiên dùng chung một tệp/database.

## 2. Hướng dẫn demo 5–7 phút
- Kiểm tra tổng quan 6 xe, 3 khách hàng, hợp đồng đã đặt/đang thuê/đã trả và 1 lịch bảo dưỡng.
- Quản lý ô tô: thêm xe với biển số duy nhất, 5 chỗ, giá 750000. Thử nhập biển số trùng.
- Khách hàng: thêm tên, điện thoại, GPLX giả lập.
- Đặt xe: chọn xe vừa thêm, khách mới, ngày hôm nay đến ngày mai, cọc 200000. Thử đặt cùng xe, cùng khoảng ngày: hệ thống phải từ chối.
- Chọn hợp đồng mới > Giao xe (đúng ngày hôm nay) > Trả xe; ngày hôm nay, phụ phí 100000.
- Với giá 750000, tổng thực tế 850000, sau trừ cọc còn 650000. Chọn Chi tiết kiểm tra.
- Tạo lịch bảo dưỡng hôm nay đến ngày mai cho xe khác đang trống. Thử đặt thuê trùng, sau đó bắt đầu/hoàn tất lịch.
- Báo cáo: doanh thu theo hợp đồng đã trả, xuất CSV. Khởi động lại để kiểm tra dữ liệu.

## 3. Quy tắc
- Ngày nhập yyyy-MM-dd. Khoảng lịch [ngày bắt đầu, ngày kết thúc), hai khoảng tiếp giáp không trùng.
- Tiền thuê = số ngày (ít nhất 1) × đơn giá tại lúc đặt + phụ phí. Trả sớm/trễ tính theo số ngày thực tế, tối thiểu 1. Tiền cọc được khấu trừ, số dư âm là hoàn lại. Hủy hợp đồng chỉ trước giao; việc hoàn cọc thực tế nằm ngoài hệ thống.
- Không đặt trong quá khứ. Không giao sớm hoặc muộn; cần hủy và đặt lại nếu đổi lịch. Xe chưa trả hoặc chưa hoàn tất bảo dưỡng không thể giao.
- Xe và khách đã có lịch sử không bị xóa. Các khoản tiền sử dụng số nguyên long, không sử dụng float.
- Báo cáo tổng giá trị hợp đồng đã trả, không phải số tiền đã đối soát.
- Tài khoản demo chỉ để minh họa phân quyền giao diện, không dùng trong sản xuất.

## 4. Mã nguồn
- App.java: khởi tạo, đăng nhập, chọn lưu trữ.
- Model.java: thực thể và trạng thái.
- RentalService.java: kiểm tra dữ liệu, lịch, chuyển trạng thái, tính toán.
- MainView.java: 6 màn hình Swing, biểu mẫu, bảng, tìm kiếm và xuất CSV.
- Repository.java: FileRepository và JdbcRepository.
- SmokeTest.java: 31 kiểm tra tự động, tạo ảnh kết xuất giao diện từ Swing.
- database/schema.sql: thiết kế quan hệ MySQL.
- docs/screens/: 6 ảnh kết xuất thực tế từ JPanel trong môi trường headless; không phải ảnh chụp tương tác hệ điều hành.
- docs/test-results.txt: kết quả chạy kiểm thử.

Biên dịch lại: Windows `build.bat`, Linux/macOS `sh build.sh`. Kiểm thử: `test.bat` hoặc `sh test.sh` (cần JDK 21). Có thể mở thư mục nguồn trong IntelliJ IDEA/Eclipse/NetBeans và chọn main class vn.autorent.App. Dự án không cần Maven.

## 5. MySQL qua JDBC (tùy chọn)
Đã viết repository và schema; chưa kiểm thử kết nối MySQL thực do không có máy chủ/driver MySQL trong môi trường xây dựng. Chế độ File I/O là chế độ đã kiểm thử.

1. Cài MySQL Server 8.0 và chạy database/schema.sql trong MySQL Workbench hoặc mysql client.
2. Tạo user riêng chỉ có quyền trên database autorent; không dùng database có dữ liệu thật vì repository ghi toàn bộ snapshot trong transaction.
3. Lấy MySQL Connector/J tương thích với JDK 21, đặt file jar vào thư mục lib/ và chỉnh đúng tên.
4. Windows CMD (ví dụ; thay user/password và tên jar thực tế):

```bat
set AUTORENT_DB_URL=jdbc:mysql://localhost:3306/autorent
set AUTORENT_DB_USER=autorent_user
set AUTORENT_DB_PASSWORD=YOUR_PASSWORD
java -cp "dist/AutoRent.jar;lib/mysql-connector-j.jar" vn.autorent.App
```

Linux/macOS: dùng export các biến môi trường, classpath phân cách bằng ':'.
Không lưu mật khẩu thật vào source. Lần đầu, nếu app_meta chưa khởi tạo, tạo dữ liệu mẫu. Không chuyển tự động dữ liệu File I/O sang SQL. JDBC được thiết kế cho một phiên sử dụng, không đảm bảo đồng thời nhiều người dùng. 

## 6. Giới hạn và hướng phát triển
Đây là đồ án học tập, chưa xác minh GPLX thật, không có thanh toán trực tuyến, không có quản lý chữ ký hợp đồng, bảo mật xác thực cấp sản xuất hoặc locking giữa nhiều phiên. Cần bổ sung đăng nhập băm mật khẩu, phân quyền trong service, giao dịch từng bản ghi và kiểm soát đồng thời trước triển khai thực tế. Giao diện Swing đã được khởi tạo/kết xuất tự động; cần demo thao tác chuột trên Windows có desktop.
