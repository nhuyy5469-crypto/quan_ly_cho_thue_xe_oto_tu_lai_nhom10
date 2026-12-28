package vn.autorent.ui;

import vn.autorent.dao.CustomerDAO;
import vn.autorent.model.Customer;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình quản lý khách hàng (CRUD bảng customers).
 */
public class CustomerPanel extends JPanel {

    private final CustomerDAO customerDAO = new CustomerDAO();

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtName = new JTextField(22);
    private final JTextField txtPhone = new JTextField(15);
    private final JTextField txtLicense = new JTextField(18);
    private final JTextField txtSearch = new JTextField(20);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Customer> currentList = new ArrayList<>();

    public CustomerPanel(boolean loadOnInit) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtId.setEditable(false);

        String[] columns = {"ID", "Họ tên", "Số điện thoại", "Số GPLX"};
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
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Số điện thoại:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtPhone, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Họ tên:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtName, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Số GPLX:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtLicense, gbc);

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnRefresh = new JButton("Làm mới");
        JButton btnSearch = new JButton("Tìm");

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnRefresh.addActionListener(e -> {
            clearForm();
            txtSearch.setText("");
            loadData();
        });
        btnSearch.addActionListener(e -> searchCustomers());
        txtSearch.addActionListener(e -> searchCustomers());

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

    // Tải toàn bộ danh sách khách hàng từ MySQL lên JTable
    public void loadData() {
        try {
            currentList = customerDAO.findAll();
            showCustomers(currentList);
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    // Tìm kiếm khách hàng theo từ khóa
    private void searchCustomers() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }
        try {
            currentList = customerDAO.search(keyword);
            showCustomers(currentList);
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    // Đưa danh sách khách hàng vào bảng
    private void showCustomers(List<Customer> list) {
        tableModel.setRowCount(0);
        for (Customer customer : list) {
            tableModel.addRow(new Object[]{
                    customer.getId(),
                    customer.getName(),
                    customer.getPhone(),
                    customer.getLicense()
            });
        }
    }

    // Khi bấm vào một dòng trên bảng thì hiển thị dữ liệu lên form
    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        Customer customer = currentList.get(row);
        txtId.setText(String.valueOf(customer.getId()));
        txtName.setText(customer.getName());
        txtPhone.setText(customer.getPhone());
        txtLicense.setText(customer.getLicense());
    }

    // Đọc và kiểm tra hợp lệ dữ liệu nhập từ form
    private Customer readForm(boolean requireId) {
        int id = 0;
        if (requireId) {
            String idText = txtId.getText().trim();
            if (idText.isEmpty()) {
                showError("Vui lòng chọn một khách hàng trong bảng.");
                return null;
            }
            id = Integer.parseInt(idText);
        }

        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String license = txtLicense.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || license.isEmpty()) {
            showError("Vui lòng nhập đầy đủ họ tên, số điện thoại và số GPLX.");
            return null;
        }

        if (!phone.matches("\\d{8,15}")) {
            showError("Số điện thoại phải gồm 8 đến 15 chữ số.");
            return null;
        }

        return new Customer(id, name, phone, license);
    }

    private void addCustomer() {
        Customer customer = readForm(false);
        if (customer == null) {
            return;
        }
        try {
            customerDAO.insert(customer);
            JOptionPane.showMessageDialog(this, "Đã thêm khách hàng thành công.");
            clearForm();
            loadData();
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void updateCustomer() {
        Customer customer = readForm(true);
        if (customer == null) {
            return;
        }
        try {
            boolean updated = customerDAO.update(customer);
            if (updated) {
                JOptionPane.showMessageDialog(this, "Đã cập nhật khách hàng thành công.");
                clearForm();
                loadData();
            } else {
                showError("Không tìm thấy khách hàng cần sửa.");
            }
        } catch (SQLException e) {
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void deleteCustomer() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            showError("Vui lòng chọn một khách hàng trong bảng để xóa.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa khách hàng " + txtName.getText().trim() + " không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            boolean deleted = customerDAO.delete(id);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Đã xóa khách hàng thành công.");
                clearForm();
                loadData();
            } else {
                showError("Không tìm thấy khách hàng cần xóa.");
            }
        } catch (SQLException e) {
            // Bắt lỗi khóa ngoại nếu khách hàng đang có hợp đồng thuê
            showError(DBConnection.getErrorMessage(e));
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtLicense.setText("");
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
