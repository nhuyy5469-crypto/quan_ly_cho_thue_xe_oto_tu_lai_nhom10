package vn.autorent.dao;

import vn.autorent.model.Rental;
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
 * Lớp thao tác dữ liệu bảng rentals (CRUD bằng JDBC thuần).
 */
public class RentalDAO {

    // Câu SELECT dùng JOIN để lấy thêm tên xe và tên khách hàng hiển thị lên JTable
    private static final String BASE_SELECT =
            "SELECT r.id, r.car_id, r.customer_id, r.start_date, r.end_date, "
                    + "r.deposit, r.total, r.status, "
                    + "CONCAT(c.plate, ' - ', c.name) AS car_label, "
                    + "k.name AS customer_name "
                    + "FROM rentals r "
                    + "JOIN cars c ON r.car_id = c.id "
                    + "JOIN customers k ON r.customer_id = k.id ";

    // Lấy toàn bộ danh sách hợp đồng thuê
    public List<Rental> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY r.id";
        List<Rental> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // Tìm kiếm hợp đồng theo biển số, tên xe, tên khách hàng hoặc trạng thái
    public List<Rental> search(String keyword) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE c.plate LIKE ? OR c.name LIKE ? OR k.name LIKE ? OR r.status LIKE ? "
                + "ORDER BY r.id";
        String pattern = "%" + keyword + "%";
        List<Rental> list = new ArrayList<>();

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

    // Thêm đúng 1 hợp đồng thuê mới
    public int insert(Rental rental) throws SQLException {
        String sql = "INSERT INTO rentals (car_id, customer_id, start_date, end_date, deposit, total, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, rental.getCarId());
            ps.setInt(2, rental.getCustomerId());
            ps.setDate(3, Date.valueOf(rental.getStartDate()));
            ps.setDate(4, Date.valueOf(rental.getEndDate()));
            ps.setLong(5, rental.getDeposit());
            ps.setLong(6, rental.getTotal());
            ps.setString(7, rental.getStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    rental.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    // Cập nhật đúng 1 hợp đồng thuê theo id
    public boolean update(Rental rental) throws SQLException {
        String sql = "UPDATE rentals SET car_id = ?, customer_id = ?, start_date = ?, "
                + "end_date = ?, deposit = ?, total = ?, status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rental.getCarId());
            ps.setInt(2, rental.getCustomerId());
            ps.setDate(3, Date.valueOf(rental.getStartDate()));
            ps.setDate(4, Date.valueOf(rental.getEndDate()));
            ps.setLong(5, rental.getDeposit());
            ps.setLong(6, rental.getTotal());
            ps.setString(7, rental.getStatus());
            ps.setInt(8, rental.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa đúng 1 hợp đồng thuê theo id
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM rentals WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Chuyển một dòng ResultSet thành đối tượng Rental
    private Rental mapRow(ResultSet rs) throws SQLException {
        Rental rental = new Rental(
                rs.getInt("id"),
                rs.getInt("car_id"),
                rs.getInt("customer_id"),
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate(),
                rs.getLong("deposit"),
                rs.getLong("total"),
                rs.getString("status")
        );
        rental.setCarLabel(rs.getString("car_label"));
        rental.setCustomerName(rs.getString("customer_name"));
        return rental;
    }
}
