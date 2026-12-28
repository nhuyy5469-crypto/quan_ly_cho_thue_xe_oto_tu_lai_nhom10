package vn.autorent.dao;

import vn.autorent.model.Customer;
import vn.autorent.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp thao tác dữ liệu bảng customers (CRUD bằng JDBC thuần).
 */
public class CustomerDAO {

    // Lấy toàn bộ danh sách khách hàng
    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT id, name, phone, license FROM customers ORDER BY id";
        List<Customer> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // Tìm kiếm khách hàng theo họ tên, số điện thoại hoặc số GPLX
    public List<Customer> search(String keyword) throws SQLException {
        String sql = "SELECT id, name, phone, license FROM customers "
                + "WHERE name LIKE ? OR phone LIKE ? OR license LIKE ? ORDER BY id";
        String pattern = "%" + keyword + "%";
        List<Customer> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Thêm đúng 1 khách hàng mới vào bảng customers
    public int insert(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (name, phone, license) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getLicense());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    customer.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    // Cập nhật đúng 1 khách hàng theo id
    public boolean update(Customer customer) throws SQLException {
        String sql = "UPDATE customers SET name = ?, phone = ?, license = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getLicense());
            ps.setInt(4, customer.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Xóa đúng 1 khách hàng theo id
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM customers WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Chuyển một dòng ResultSet thành đối tượng Customer
    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("license")
        );
    }
}
