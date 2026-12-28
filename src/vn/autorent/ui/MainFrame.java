package vn.autorent.ui;

import vn.autorent.util.DBConnection;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Cửa sổ chính của ứng dụng: chỉ gồm một JTabbedPane có 4 tab.
 */
public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("AutoRent - Quản lý cho thuê ô tô tự lái");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        // Kiểm tra kết nối MySQL trước khi tải dữ liệu để chỉ hiện 1 thông báo lỗi nếu chưa kết nối được
        boolean connected = checkDatabaseConnection();

        CarPanel carPanel = new CarPanel(connected);
        CustomerPanel customerPanel = new CustomerPanel(connected);
        RentalPanel rentalPanel = new RentalPanel(connected);
        MaintenancePanel maintenancePanel = new MaintenancePanel(connected);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Ô tô", carPanel);
        tabbedPane.addTab("Khách hàng", customerPanel);
        tabbedPane.addTab("Hợp đồng thuê", rentalPanel);
        tabbedPane.addTab("Bảo dưỡng", maintenancePanel);

        // Khi chuyển tab, tải lại dữ liệu và JComboBox từ MySQL
        tabbedPane.addChangeListener(e -> {
            int index = tabbedPane.getSelectedIndex();
            if (index == 0) {
                carPanel.loadData();
            } else if (index == 1) {
                customerPanel.loadData();
            } else if (index == 2) {
                if (rentalPanel.loadComboData()) {
                    rentalPanel.loadData();
                }
            } else if (index == 3) {
                if (maintenancePanel.loadComboData()) {
                    maintenancePanel.loadData();
                }
            }
        });

        setContentPane(tabbedPane);
    }

    private boolean checkDatabaseConnection() {
        try (Connection conn = DBConnection.getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    DBConnection.getErrorMessage(e),
                    "Lỗi kết nối MySQL",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }
}
