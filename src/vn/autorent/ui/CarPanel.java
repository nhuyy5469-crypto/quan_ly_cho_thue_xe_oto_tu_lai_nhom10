package vn.autorent.ui;

import vn.autorent.dao.CarDAO;
import vn.autorent.model.Car;
import vn.autorent.util.DBConnection;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình quản lý ô tô (CRUD bảng cars).
 */
public class CarPanel extends JPanel {

    private final CarDAO carDAO = new CarDAO();
    private final DecimalFormat moneyFormat = new DecimalFormat("#,###");

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtPlate = new JTextField(15);
    private final JTextField txtName = new JTextField(20);
    private final JTextField txtSeats = new JTextField(8);
    private final JTextField txtRate = new JTextField(12);
    private final JTextField txtSearch = new JTextField(20);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Car> currentList = new ArrayList<>();

    public CarPanel(boolean loadOnInit) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtId.setEditable(false);

        String[] columns = {"ID", "Biển số", "Tên xe", "Số chỗ", "Giá thuê/ngày (VNĐ)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        add(createTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (loadOnInit) {
            loadData();
        }
    }

    // Tạo vùng nhập liệu, nút chức năng và ô tìm kiếm
    private JPanel createTopPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin ô tô"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Biển số:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtPlate, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Tên xe:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(txtName, gbc);

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Số chỗ:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtSeats, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Giá thuê/ngày:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtRate, gbc);

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnRefresh = new JButton("Làm mới");
        JButton btnSearch = new JButton("Tìm");

        btnAdd.addActionListener(e -> addCar());
        btnUpdate.addActionListener(e -> updateCar());
        btnDelete.addActionListener(e -> deleteCar());
        btnRefresh.addActionListener(e -> {
            clearForm();
            txtSearch.setText("");
            loadData();
        });
        btnSearch.addActionListener(e -> searchCars());
        txtSearch.addActionListener(e -> searchCars());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        searchPanel.add(new JLabel("Tìm kiếm:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.add(buttonPanel, BorderLayout.WEST);
        actionBar.add(searchPanel, BorderLayout.EAST);

        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(actionBar, BorderLayout.SOUTH);
        return topPanel;
    }

    // Tải toàn bộ danh sách ô tô từ MySQL lên JTable
    public void loadData() {
        try {
            currentList = carDAO.findAll();
            showCars(currentList);
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    // Tìm kiếm ô tô theo từ khóa
    private void searchCars() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }
        try {
            currentList = carDAO.search(keyword);
            showCars(currentList);
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    // Đưa danh sách ô tô vào bảng
    private void showCars(List<Car> list) {
        tableModel.setRowCount(0);
        for (Car car : list) {
            tableModel.addRow(new Object[]{
                    car.getId(),
                    car.getPlate(),
                    car.getName(),
                    car.getSeats(),
                    moneyFormat.format(car.getRate())
            });
        }
    }

    // Khi bấm vào một dòng trên bảng thì hiển thị dữ liệu lên form
    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        Car car = currentList.get(row);
        txtId.setText(String.valueOf(car.getId()));
        txtPlate.setText(car.getPlate());
        txtName.setText(car.getName());
        txtSeats.setText(String.valueOf(car.getSeats()));
        txtRate.setText(String.valueOf(car.getRate()));
    }

    // Đọc và kiểm tra hợp lệ dữ liệu nhập từ form
    private Car readForm(boolean requireId) {
        int id = 0;
        if (requireId) {
            String idText = txtId.getText().trim();
            if (idText.isEmpty()) {
                showError("Vui lòng chọn một ô tô trong bảng.");
                return null;
            }
            id = Integer.parseInt(idText);
        }

        String plate = txtPlate.getText().trim();
        String name = txtName.getText().trim();
        String seatsText = txtSeats.getText().trim();
        String rateText = txtRate.getText().trim();

        if (plate.isEmpty() || name.isEmpty() || seatsText.isEmpty() || rateText.isEmpty()) {
            showError("Vui lòng nhập đầy đủ biển số, tên xe, số chỗ và giá thuê.");
            return null;
        }

        int seats;
        try {
            seats = Integer.parseInt(seatsText);
        } catch (NumberFormatException e) {
            showError("Số chỗ phải là số nguyên.");
            return null;
        }
        if (seats <= 0) {
            showError("Số chỗ phải lớn hơn 0.");
            return null;
        }

        long rate;
        try {
            rate = Long.parseLong(rateText);
        } catch (NumberFormatException e) {
            showError("Giá thuê phải là số nguyên (VNĐ).");
            return null;
        }
        if (rate <= 0) {
            showError("Giá thuê phải lớn hơn 0.");
            return null;
        }

        return new Car(id, plate, name, seats, rate);
    }

    private void addCar() {
        Car car = readForm(false);
        if (car == null) {
            return;
        }
        try {
            carDAO.insert(car);
            JOptionPane.showMessageDialog(this, "Đã thêm ô tô thành công.");
            clearForm();
            loadData();
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void updateCar() {
        Car car = readForm(true);
        if (car == null) {
            return;
        }
        try {
            boolean updated = carDAO.update(car);
            if (updated) {
                JOptionPane.showMessageDialog(this, "Đã cập nhật ô tô thành công.");
                clearForm();
                loadData();
            } else {
                showError("Không tìm thấy ô tô cần sửa.");
            }
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void deleteCar() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            showError("Vui lòng chọn một ô tô trong bảng để xóa.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa ô tô biển số " + txtPlate.getText().trim() + " không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            boolean deleted = carDAO.delete(id);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Đã xóa ô tô thành công.");
                clearForm();
                loadData();
            } else {
                showError("Không tìm thấy ô tô cần xóa.");
            }
        } catch (SQLException e) {
            // Bắt lỗi khóa ngoại nếu xe đang có hợp đồng hoặc lịch bảo dưỡng
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtPlate.setText("");
        txtName.setText("");
        txtSeats.setText("");
        txtRate.setText("");
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
