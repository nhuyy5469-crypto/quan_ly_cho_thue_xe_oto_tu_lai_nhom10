package vn.autorent.model;

/**
 * Lớp thực thể biểu diễn một ô tô (bảng cars).
 */
public class Car {

    private int id;
    private String plate;
    private String name;
    private int seats;
    private long rate;

    public Car() {
    }

    public Car(int id, String plate, String name, int seats, long rate) {
        this.id = id;
        this.plate = plate;
        this.name = name;
        this.seats = seats;
        this.rate = rate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public long getRate() {
        return rate;
    }

    public void setRate(long rate) {
        this.rate = rate;
    }

    // Hiển thị gọn gàng khi đưa vào JComboBox
    @Override
    public String toString() {
        return plate + " - " + name;
    }
}
