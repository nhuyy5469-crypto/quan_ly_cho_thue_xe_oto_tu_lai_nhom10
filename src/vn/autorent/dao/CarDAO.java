package vn.autorent.dao;

import vn.autorent.model.Car;
import vn.autorent.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp thao tác dữ liệu bảng cars (CRUD bằng JDBC thuần).
 */
public class CarDAO {

    // Lấy toàn bộ danh sách ô tô
    public List<Car> findAll() throws SQLException {
        String sql = "SELECT id, plate, name, seats, rate FROM cars ORDER BY id";
        List<Car> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // Tìm kiếm ô tô theo biển số hoặc tên xe
    public List<Car> search(String keyword) throws SQLException {
        String sql = "SELECT id, plate, name, seats, rate FROM cars "
                + "WHERE plate LIKE ? OR name LIKE ? ORDER BY id";
        String pattern = "%" + keyword + "%";
        List<Car> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Thêm đúng 1 ô tô mới vào bảng cars
    public int insert(Car car) throws SQLException {
        String sql = "INSERT INTO cars (plate, name, seats, rate) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, car.getPlate());
            ps.setString(2, car.getName());
            ps.setInt(3, car.getSeats());
            ps.setLong(4, car.getRate());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    car.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    // Cập nhật đúng 1 ô tô theo id
    public boolean update(Car car) throws SQLException {
        String sql = "UPDATE cars SET plate = ?, name = ?, seats = ?, rate = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, car.getPlate());
            ps.setString(2, car.getName());
            ps.setInt(3, car.getSeats());
            ps.setLong(4, car.getRate());
            ps.setInt(5, car.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa đúng 1 ô tô theo id
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM cars WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Chuyển một dòng ResultSet thành đối tượng Car
    private Car mapRow(ResultSet rs) throws SQLException {
        return new Car(
                rs.getInt("id"),
                rs.getString("plate"),
                rs.getString("name"),
                rs.getInt("seats"),
                rs.getLong("rate")
        );
    }
}
