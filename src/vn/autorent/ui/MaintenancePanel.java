package vn.autorent.ui;

import vn.autorent.dao.CarDAO;
import vn.autorent.dao.MaintenanceDAO;
import vn.autorent.model.Car;
import vn.autorent.model.Maintenance;
import vn.autorent.util.DBConnection;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình quản lý lịch bảo dưỡng (CRUD bảng maintenance).
 */
public class MaintenancePanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private static final String[] STATUS_OPTIONS = {"Đã lên lịch", "Đang bảo dưỡng", "Hoàn thành"};

    private final MaintenanceDAO maintenanceDAO = new MaintenanceDAO();
    private final CarDAO carDAO = new CarDAO();

    private final JTextField txtId = new JTextField(8);
    private final JComboBox<Car> cbCar = new JComboBox<>();
    private final JTextField txtStartDate = new JTextField(12);
    private final JTextField txtEndDate = new JTextField(12);
    private final JTextField txtDescription = new JTextField(28);
    private final JComboBox<String> cbStatus = new JComboBox<>(STATUS_OPTIONS);
    private final JTextField txtSearch = new JTextField(20);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Maintenance> currentList = new ArrayList<>();

    public MaintenancePanel(boolean loadOnInit) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtId.setEditable(false);

        String[] columns = {"ID", "Ô tô", "Ngày bắt đầu", "Ngày kết thúc", "Mô tả", "Trạng thái"};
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

        if (loadOnInit && loadComboData()) {
            loadData();
        }
    }

    // Tạo vùng nhập liệu, nút chức năng và ô tìm kiếm
    private JPanel createTopPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin bảo dưỡng (ngày theo dạng yyyy-MM-dd)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Trạng thái:"), gbc);
        gbc.gridx = 3;
        formPanel.add(cbStatus, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Ô tô:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(cbCar, gbc);

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Ngày bắt đầu:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtStartDate, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Ngày kết thúc:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtEndDate, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Mô tả:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(txtDescription, gbc);

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnRefresh = new JButton("Làm mới");
        JButton btnSearch = new JButton("Tìm");

        btnAdd.addActionListener(e -> addMaintenance());
        btnUpdate.addActionListener(e -> updateMaintenance());
        btnDelete.addActionListener(e -> deleteMaintenance());
        btnRefresh.addActionListener(e -> {
            clearForm();
            txtSearch.setText("");
            loadComboData();
            loadData();
        });
        btnSearch.addActionListener(e -> searchMaintenance());
        txtSearch.addActionListener(e -> searchMaintenance());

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

    // Nạp lại danh sách xe vào JComboBox
    public boolean loadComboData() {
        try {
            cbCar.removeAllItems();
            for (Car car : carDAO.findAll()) {
                cbCar.addItem(car);
            }
            return true;
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
            return false;
        }
    }

    // Tải toàn bộ danh sách bảo dưỡng từ MySQL lên JTable
    public void loadData() {
        try {
            currentList = maintenanceDAO.findAll();
            showMaintenance(currentList);
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    // Tìm kiếm lịch bảo dưỡng theo từ khóa
    private void searchMaintenance() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }
        try {
            currentList = maintenanceDAO.search(keyword);
            showMaintenance(currentList);
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    // Đưa danh sách bảo dưỡng vào bảng
    private void showMaintenance(List<Maintenance> list) {
        tableModel.setRowCount(0);
        for (Maintenance m : list) {
            tableModel.addRow(new Object[]{
                    m.getId(),
                    m.getCarLabel(),
                    m.getStartDate().toString(),
                    m.getEndDate().toString(),
                    m.getDescription(),
                    m.getStatus()
            });
        }
    }

    // Khi bấm vào một dòng trên bảng thì hiển thị dữ liệu lên form
    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        Maintenance item = currentList.get(row);
        txtId.setText(String.valueOf(item.getId()));
        selectCarById(item.getCarId());
        txtStartDate.setText(item.getStartDate().toString());
        txtEndDate.setText(item.getEndDate().toString());
        txtDescription.setText(item.getDescription());
        cbStatus.setSelectedItem(item.getStatus());
    }

    private void selectCarById(int carId) {
        for (int i = 0; i < cbCar.getItemCount(); i++) {
            Car car = cbCar.getItemAt(i);
            if (car.getId() == carId) {
                cbCar.setSelectedIndex(i);
                return;
            }
        }
    }

    // Đọc và kiểm tra hợp lệ dữ liệu nhập từ form
    private Maintenance readForm(boolean requireId) {
        int id = 0;
        if (requireId) {
            String idText = txtId.getText().trim();
            if (idText.isEmpty()) {
                showError("Vui lòng chọn một lịch bảo dưỡng trong bảng.");
                return null;
            }
            id = Integer.parseInt(idText);
        }

        Car selectedCar = (Car) cbCar.getSelectedItem();
        if (selectedCar == null) {
            showError("Chưa có ô tô nào để chọn. Hãy thêm ô tô trước.");
            return null;
        }

        String startText = txtStartDate.getText().trim();
        String endText = txtEndDate.getText().trim();
        String description = txtDescription.getText().trim();

        if (startText.isEmpty() || endText.isEmpty() || description.isEmpty()) {
            showError("Vui lòng nhập đầy đủ ngày bắt đầu, ngày kết thúc và mô tả.");
            return null;
        }

        LocalDate startDate;
        LocalDate endDate;
        try {
            startDate = LocalDate.parse(startText, DATE_FORMAT);
            endDate = LocalDate.parse(endText, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            showError("Ngày phải đúng định dạng yyyy-MM-dd (ví dụ: 2026-12-27).");
            return null;
        }

        if (!endDate.isAfter(startDate)) {
            showError("Ngày kết thúc phải sau ngày bắt đầu.");
            return null;
        }

        String status = (String) cbStatus.getSelectedItem();
        return new Maintenance(id, selectedCar.getId(), startDate, endDate, description, status);
    }

    private void addMaintenance() {
        Maintenance item = readForm(false);
        if (item == null) {
            return;
        }
        try {
            maintenanceDAO.insert(item);
            JOptionPane.showMessageDialog(this, "Đã thêm lịch bảo dưỡng thành công.");
            clearForm();
            loadData();
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void updateMaintenance() {
        Maintenance item = readForm(true);
        if (item == null) {
            return;
        }
        try {
            boolean updated = maintenanceDAO.update(item);
            if (updated) {
                JOptionPane.showMessageDialog(this, "Đã cập nhật lịch bảo dưỡng thành công.");
                clearForm();
                loadData();
            } else {
                showError("Không tìm thấy lịch bảo dưỡng cần sửa.");
            }
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void deleteMaintenance() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            showError("Vui lòng chọn một lịch bảo dưỡng trong bảng để xóa.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa lịch bảo dưỡng mã " + idText + " không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            boolean deleted = maintenanceDAO.delete(id);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Đã xóa lịch bảo dưỡng thành công.");
                clearForm();
                loadData();
            } else {
                showError("Không tìm thấy lịch bảo dưỡng cần xóa.");
            }
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtStartDate.setText("");
        txtEndDate.setText("");
        txtDescription.setText("");
        cbStatus.setSelectedIndex(0);
        if (cbCar.getItemCount() > 0) {
            cbCar.setSelectedIndex(0);
        }
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
