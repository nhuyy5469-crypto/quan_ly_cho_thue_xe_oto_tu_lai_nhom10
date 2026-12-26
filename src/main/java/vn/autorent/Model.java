package vn.autorent;

import java.time.LocalDate;
import java.util.*;

public final class Model {
    public record Car(int id, String plate, String name, int seats, long rate) {}
    public record Customer(int id, String name, String phone, String license) {}
    public enum Status { BOOKED, ACTIVE, RETURNED, CANCELLED }
    public enum MaintenanceStatus { PLANNED, IN_PROGRESS, DONE, CANCELLED }
    public record Rental(int id, int carId, int customerId, LocalDate start, LocalDate end,
                         long rate, long deposit, Status status, LocalDate actualEnd, long extra) {
        public long plannedTotal() { return Math.multiplyExact(Math.max(1, java.time.temporal.ChronoUnit.DAYS.between(start,end)),rate); }
        public long finalTotal() { return actualEnd == null ? plannedTotal() :
            Math.addExact(Math.multiplyExact(Math.max(1,java.time.temporal.ChronoUnit.DAYS.between(start,actualEnd)),rate),extra); }
    }
    public record Maintenance(int id, int carId, LocalDate start, LocalDate end, String description, MaintenanceStatus status) {}
    public static final class Data {
        public final List<Car> cars = new ArrayList<>();
        public final List<Customer> customers = new ArrayList<>();
        public final List<Rental> rentals = new ArrayList<>();
        public final List<Maintenance> maintenance = new ArrayList<>();
        public Data copy() { Data n=new Data(); n.cars.addAll(cars); n.customers.addAll(customers); n.rentals.addAll(rentals); n.maintenance.addAll(maintenance); return n; }
        public Car car(int id){return cars.stream().filter(x->x.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Không tìm thấy xe."));}
        public Customer customer(int id){return customers.stream().filter(x->x.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Không tìm thấy khách hàng."));}
        public Rental rental(int id){return rentals.stream().filter(x->x.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Không tìm thấy hợp đồng."));}
        public Maintenance maintenance(int id){return maintenance.stream().filter(x->x.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Không tìm thấy lịch bảo dưỡng."));}
    }
    private Model(){}
}
