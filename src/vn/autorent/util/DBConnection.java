package vn.autorent.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lớp tạo kết nối đến cơ sở dữ liệu MySQL qua JDBC.
 * Chương trình chỉ đọc/ghi MySQL, không chuyển sang lưu file khi lỗi.
 */
public class DBConnection {

    // Đường dẫn kết nối MySQL (múi giờ Việt Nam, hỗ trợ tiếng Việt UTF-8)
    private static final String URL =
            "jdbc:mysql://localhost:3306/autorent?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8";

    // Tài khoản MySQL
    private static final String USER = "root";

    // Sửa mật khẩu MySQL của máy bạn tại đây
    private static final String PASSWORD = "Huy17092006!";

    private DBConnection() {
    }

    // Mở một kết nối mới tới database autorent
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Chuyển mã lỗi SQL phổ biến của MySQL sang thông báo tiếng Việt dễ hiểu
    public static String getErrorMessage(SQLException e) {
        String message = e.getMessage() == null ? "" : e.getMessage();
        if (message.contains("No suitable driver")) {
            return "Thiếu thư viện MySQL Connector/J trong thư mục lib/. Hãy tải file mysql-connector-j-*.jar đặt vào lib/ rồi chạy lại.";
        }

        int code = e.getErrorCode();
        if (code == 1451) {
            return "Không thể xóa vì dữ liệu này đang được sử dụng ở bảng khác.";
        }
        if (code == 1062) {
            return "Dữ liệu bị trùng (biển số xe hoặc số GPLX đã tồn tại).";
        }
        if (code == 1452) {
            return "Xe hoặc khách hàng được chọn không tồn tại trong hệ thống.";
        }
        if (code == 3819) {
            return "Dữ liệu không hợp lệ theo ràng buộc cơ sở dữ liệu (ví dụ: ngày kết thúc phải sau ngày bắt đầu, số chỗ và giá thuê phải > 0).";
        }
        if (code == 1045) {
            return "Sai tài khoản hoặc mật khẩu MySQL. Hãy sửa USER/PASSWORD trong src/vn/autorent/util/DBConnection.java.";
        }
        if (code == 1049) {
            return "Chưa có cơ sở dữ liệu autorent. Hãy chạy file database/schema.sql trong MySQL trước.";
        }
        if (code == 0) {
            return "Không kết nối được tới MySQL. Hãy kiểm tra dịch vụ MySQL và thông tin trong DBConnection.java.";
        }
        return "Lỗi cơ sở dữ liệu (" + code + "): " + message;
    }
}
