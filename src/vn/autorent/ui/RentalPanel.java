package vn.autorent.ui;

import vn.autorent.dao.CarDAO;
import vn.autorent.dao.CustomerDAO;
import vn.autorent.dao.RentalDAO;
import vn.autorent.model.Car;
import vn.autorent.model.Customer;
import vn.autorent.model.Rental;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình quản lý hợp đồng thuê xe (CRUD bảng rentals).
 */
public class RentalPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private static final String[] STATUS_OPTIONS = {"Đang thuê", "Đã hoàn thành", "Đã hủy"};

    private final RentalDAO rentalDAO = new RentalDAO();
    private final CarDAO carDAO = new CarDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final DecimalFormat moneyFormat = new DecimalFormat("#,###");

    private final JTextField txtId = new JTextField(8);
    private final JComboBox<Car> cbCar = new JComboBox<>();
    private final JComboBox<Customer> cbCustomer = new JComboBox<>();
    private final JTextField txtStartDate = new JTextField(12);
    private final JTextField txtEndDate = new JTextField(12);
    private final JTextField txtDeposit = new JTextField(12);
    private final JTextField txtTotal = new JTextField(12);
    private final JComboBox<String> cbStatus = new JComboBox<>(STATUS_OPTIONS);
    private final JTextField txtSearch = new JTextField(20);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Rental> currentList = new ArrayList<>();

    public RentalPanel(boolean loadOnInit) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtId.setEditable(false);
        txtTotal.setEditable(false);

        String[] columns = {
                "ID", "Ô tô", "Khách hàng", "Ngày bắt đầu",
                "Ngày kết thúc", "Tiền cọc (VNĐ)", "Tổng tiền (VNĐ)", "Trạng thái"
        };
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

        // Tự động tính lại tổng tiền khi đổi xe hoặc sửa ngày thuê
        cbCar.addActionListener(e -> updateTotalPreview());
        DocumentListener dateListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateTotalPreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateTotalPreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateTotalPreview();
            }
        };
        txtStartDate.getDocument().addDocumentListener(dateListener);
        txtEndDate.getDocument().addDocumentListener(dateListener);

        add(createTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (loadOnInit && loadComboData()) {
            loadData();
        }
    }

    // Tạo vùng nhập liệu, nút chức năng và ô tìm kiếm
    private JPanel createTopPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin hợp đồng thuê (ngày theo dạng yyyy-MM-dd)"));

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
        formPanel.add(cbCar, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Khách hàng:"), gbc);
        gbc.gridx = 3;
        formPanel.add(cbCustomer, gbc);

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
        formPanel.add(new JLabel("Tiền cọc (VNĐ):"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtDeposit, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Tổng tiền (tự tính):"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtTotal, gbc);

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnRefresh = new JButton("Làm mới");
        JButton btnSearch = new JButton("Tìm");

        btnAdd.addActionListener(e -> addRental());
        btnUpdate.addActionListener(e -> updateRental());
        btnDelete.addActionListener(e -> deleteRental());
        btnRefresh.addActionListener(e -> {
            clearForm();
            txtSearch.setText("");
            loadComboData();
            loadData();
        });
        btnSearch.addActionListener(e -> searchRentals());
        txtSearch.addActionListener(e -> searchRentals());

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

    // Nạp lại danh sách xe và khách hàng vào JComboBox
    public boolean loadComboData() {
        try {
            cbCar.removeAllItems();
            for (Car car : carDAO.findAll()) {
                cbCar.addItem(car);
            }
            cbCustomer.removeAllItems();
            for (Customer customer : customerDAO.findAll()) {
                cbCustomer.addItem(customer);
            }
            updateTotalPreview();
            return true;
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
            return false;
        }
    }

    // Tải toàn bộ danh sách hợp đồng thuê từ MySQL lên JTable
    public void loadData() {
        try {
            currentList = rentalDAO.findAll();
            showRentals(currentList);
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    // Tìm kiếm hợp đồng thuê theo từ khóa
    private void searchRentals() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }
        try {
            currentList = rentalDAO.search(keyword);
            showRentals(currentList);
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    // Đưa danh sách hợp đồng vào bảng
    private void showRentals(List<Rental> list) {
        tableModel.setRowCount(0);
        for (Rental r : list) {
            tableModel.addRow(new Object[]{
                    r.getId(),
                    r.getCarLabel(),
                    r.getCustomerName(),
                    r.getStartDate().toString(),
                    r.getEndDate().toString(),
                    moneyFormat.format(r.getDeposit()),
                    moneyFormat.format(r.getTotal()),
                    r.getStatus()
            });
        }
    }

    // Khi bấm vào một dòng trên bảng thì hiển thị dữ liệu lên form
    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        Rental rental = currentList.get(row);
        txtId.setText(String.valueOf(rental.getId()));
        selectCarById(rental.getCarId());
        selectCustomerById(rental.getCustomerId());
        txtStartDate.setText(rental.getStartDate().toString());
        txtEndDate.setText(rental.getEndDate().toString());
        txtDeposit.setText(String.valueOf(rental.getDeposit()));
        txtTotal.setText(moneyFormat.format(rental.getTotal()));
        cbStatus.setSelectedItem(rental.getStatus());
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

    private void selectCustomerById(int customerId) {
        for (int i = 0; i < cbCustomer.getItemCount(); i++) {
            Customer customer = cbCustomer.getItemAt(i);
            if (customer.getId() == customerId) {
                cbCustomer.setSelectedIndex(i);
                return;
            }
        }
    }

    // Tính nhanh tổng tiền hiển thị trên ô txtTotal: total = số ngày thuê x giá thuê của xe
    private void updateTotalPreview() {
        Car selectedCar = (Car) cbCar.getSelectedItem();
        if (selectedCar == null) {
            txtTotal.setText("");
            return;
        }
        String startText = txtStartDate.getText().trim();
        String endText = txtEndDate.getText().trim();
        if (startText.isEmpty() || endText.isEmpty()) {
            txtTotal.setText("");
            return;
        }
        try {
            LocalDate startDate = LocalDate.parse(startText, DATE_FORMAT);
            LocalDate endDate = LocalDate.parse(endText, DATE_FORMAT);
            if (!endDate.isAfter(startDate)) {
                txtTotal.setText("");
                return;
            }
            long days = ChronoUnit.DAYS.between(startDate, endDate);
            long total = days * selectedCar.getRate();
            txtTotal.setText(moneyFormat.format(total));
        } catch (DateTimeParseException e) {
            txtTotal.setText("");
        }
    }

    // Đọc và kiểm tra hợp lệ dữ liệu nhập từ form
    private Rental readForm(boolean requireId) {
        int id = 0;
        if (requireId) {
            String idText = txtId.getText().trim();
            if (idText.isEmpty()) {
                showError("Vui lòng chọn một hợp đồng trong bảng.");
                return null;
            }
            id = Integer.parseInt(idText);
        }

        Car selectedCar = (Car) cbCar.getSelectedItem();
        Customer selectedCustomer = (Customer) cbCustomer.getSelectedItem();
        if (selectedCar == null) {
            showError("Chưa có ô tô nào để chọn. Hãy thêm ô tô trước.");
            return null;
        }
        if (selectedCustomer == null) {
            showError("Chưa có khách hàng nào để chọn. Hãy thêm khách hàng trước.");
            return null;
        }

        String startText = txtStartDate.getText().trim();
        String endText = txtEndDate.getText().trim();
        String depositText = txtDeposit.getText().trim();

        if (startText.isEmpty() || endText.isEmpty() || depositText.isEmpty()) {
            showError("Vui lòng nhập đầy đủ ngày bắt đầu, ngày kết thúc và tiền cọc.");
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

        long deposit;
        try {
            deposit = Long.parseLong(depositText);
        } catch (NumberFormatException e) {
            showError("Tiền cọc phải là số nguyên (VNĐ).");
            return null;
        }
        if (deposit < 0) {
            showError("Tiền cọc không được âm.");
            return null;
        }

        // Công thức tính tổng tiền: số ngày thuê x giá thuê/ngày của xe
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        long total = days * selectedCar.getRate();
        String status = (String) cbStatus.getSelectedItem();

        return new Rental(
                id,
                selectedCar.getId(),
                selectedCustomer.getId(),
                startDate,
                endDate,
                deposit,
                total,
                status
        );
    }

    private void addRental() {
        Rental rental = readForm(false);
        if (rental == null) {
            return;
        }
        try {
            rentalDAO.insert(rental);
            JOptionPane.showMessageDialog(this, "Đã thêm hợp đồng thuê thành công.");
            clearForm();
            loadData();
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void updateRental() {
        Rental rental = readForm(true);
        if (rental == null) {
            return;
        }
        try {
            boolean updated = rentalDAO.update(rental);
            if (updated) {
                JOptionPane.showMessageDialog(this, "Đã cập nhật hợp đồng thuê thành công.");
                clearForm();
                loadData();
            } else {
                showError("Không tìm thấy hợp đồng cần sửa.");
            }
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void deleteRental() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            showError("Vui lòng chọn một hợp đồng trong bảng để xóa.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa hợp đồng mã " + idText + " không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            boolean deleted = rentalDAO.delete(id);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Đã xóa hợp đồng thuê thành công.");
                clearForm();
                loadData();
            } else {
                showError("Không tìm thấy hợp đồng cần xóa.");
            }
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtStartDate.setText("");
        txtEndDate.setText("");
        txtDeposit.setText("");
        txtTotal.setText("");
        cbStatus.setSelectedIndex(0);
        if (cbCar.getItemCount() > 0) {
            cbCar.setSelectedIndex(0);
        }
        if (cbCustomer.getItemCount() > 0) {
            cbCustomer.setSelectedIndex(0);
        }
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
