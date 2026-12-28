package vn.autorent.model;

/**
 * Lớp thực thể biểu diễn một khách hàng (bảng customers).
 */
public class Customer {

    private int id;
    private String name;
    private String phone;
    private String license;

    public Customer() {
    }

    public Customer(int id, String name, String phone, String license) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.license = license;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLicense() {
        return license;
    }

    public void setLicense(String license) {
        this.license = license;
    }

    // Hiển thị gọn gàng khi đưa vào JComboBox
    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
