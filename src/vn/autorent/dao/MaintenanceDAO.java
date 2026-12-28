package vn.autorent.dao;

import vn.autorent.model.Maintenance;
import vn.autorent.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp thao tác dữ liệu bảng maintenance (CRUD bằng JDBC thuần).
 */
public class MaintenanceDAO {

    // Câu SELECT dùng JOIN để lấy thêm biển số và tên xe hiển thị lên JTable
    private static final String BASE_SELECT =
            "SELECT m.id, m.car_id, m.start_date, m.end_date, m.description, m.status, "
                    + "CONCAT(c.plate, ' - ', c.name) AS car_label "
                    + "FROM maintenance m "
                    + "JOIN cars c ON m.car_id = c.id ";

    // Lấy toàn bộ danh sách lịch bảo dưỡng
    public List<Maintenance> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY m.id";
        List<Maintenance> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // Tìm kiếm lịch bảo dưỡng theo biển số, tên xe, mô tả hoặc trạng thái
    public List<Maintenance> search(String keyword) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE c.plate LIKE ? OR c.name LIKE ? OR m.description LIKE ? OR m.status LIKE ? "
                + "ORDER BY m.id";
        String pattern = "%" + keyword + "%";
        List<Maintenance> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Thêm đúng 1 lịch bảo dưỡng mới
    public int insert(Maintenance item) throws SQLException {
        String sql = "INSERT INTO maintenance (car_id, start_date, end_date, description, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getCarId());
            ps.setDate(2, Date.valueOf(item.getStartDate()));
            ps.setDate(3, Date.valueOf(item.getEndDate()));
            ps.setString(4, item.getDescription());
            ps.setString(5, item.getStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    item.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    // Cập nhật đúng 1 lịch bảo dưỡng theo id
    public boolean update(Maintenance item) throws SQLException {
        String sql = "UPDATE maintenance SET car_id = ?, start_date = ?, end_date = ?, "
                + "description = ?, status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getCarId());
            ps.setDate(2, Date.valueOf(item.getStartDate()));
            ps.setDate(3, Date.valueOf(item.getEndDate()));
            ps.setString(4, item.getDescription());
            ps.setString(5, item.getStatus());
            ps.setInt(6, item.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa đúng 1 lịch bảo dưỡng theo id
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM maintenance WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Chuyển một dòng ResultSet thành đối tượng Maintenance
    private Maintenance mapRow(ResultSet rs) throws SQLException {
        Maintenance item = new Maintenance(
                rs.getInt("id"),
                rs.getInt("car_id"),
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate(),
                rs.getString("description"),
                rs.getString("status")
        );
        item.setCarLabel(rs.getString("car_label"));
        return item;
    }
}
