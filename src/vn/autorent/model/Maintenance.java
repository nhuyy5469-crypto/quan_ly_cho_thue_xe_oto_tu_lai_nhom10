package vn.autorent.model;

import java.time.LocalDate;

/**
 * Lớp thực thể biểu diễn một lịch bảo dưỡng xe (bảng maintenance).
 */
public class Maintenance {

    private int id;
    private int carId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private String status;

    // Trường phụ lấy từ JOIN để hiển thị biển số và tên xe trên JTable
    private String carLabel;

    public Maintenance() {
    }

    public Maintenance(int id, int carId, LocalDate startDate,
                       LocalDate endDate, String description, String status) {
        this.id = id;
        this.carId = carId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.description = description;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCarId() {
        return carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCarLabel() {
        return carLabel;
    }

    public void setCarLabel(String carLabel) {
        this.carLabel = carLabel;
    }
}
