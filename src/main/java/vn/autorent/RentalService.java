package vn.autorent;

import java.time.*;
import java.util.*;
import java.util.function.Consumer;
import static vn.autorent.Model.*;

public final class RentalService {
    private final Repository repo;
    private Data data;
    RentalService(Repository repo) throws Exception {
        this.repo=repo; data=repo.load(); if(data==null){data=seed();repo.save(data);}
    }
    public Data snapshot(){return data.copy();}
    public String storageLabel(){return repo.label();}
    private void commit(Consumer<Data> change){
        Data next=data.copy();change.accept(next);
        try{repo.save(next);}catch(Exception e){throw new IllegalStateException("Không lưu được dữ liệu: "+e.getMessage(),e);}
        data=next;
    }
    static void require(boolean ok,String msg){if(!ok)throw new IllegalArgumentException(msg);}
    static String required(String s,String label,int max){
        s=s==null?"":s.trim(); require(!s.isBlank(),label+" không được để trống.");require(s.length()<=max,label+" quá dài.");return s;
    }
    static void money(long m){require(m>=0 && m<=1_000_000_000L,"Số tiền phải từ 0 đến 1 tỷ đồng.");}
    static void range(LocalDate a, LocalDate b){require(a!=null&&b!=null&&b.isAfter(a),"Ngày kết thúc phải sau ngày bắt đầu.");require(java.time.temporal.ChronoUnit.DAYS.between(a,b)<=366,"Khoảng thời gian tối đa 366 ngày.");}
    static boolean overlaps(LocalDate a,LocalDate b, LocalDate c,LocalDate d){return a.isBefore(d)&&c.isBefore(b);}
    static boolean open(Rental r){return r.status()==Status.BOOKED||r.status()==Status.ACTIVE;}
    static boolean open(Maintenance m){return m.status()==MaintenanceStatus.PLANNED||m.status()==MaintenanceStatus.IN_PROGRESS;}
    public boolean available(int carId,LocalDate a,LocalDate b){range(a,b);data.car(carId);return available(data,carId,a,b);}
    static boolean available(Data d,int carId,LocalDate a,LocalDate b) {
        LocalDate today=LocalDate.now();
        return d.rentals.stream().noneMatch(r->r.carId()==carId&&open(r)&&
            (overlaps(a,b,r.start(),r.end())||(r.status()==Status.ACTIVE&&!r.end().isAfter(today)&&b.isAfter(today))))
            && d.maintenance.stream().noneMatch(m->m.carId()==carId&&open(m)&&
            (overlaps(a,b,m.start(),m.end())||(m.status()==MaintenanceStatus.IN_PROGRESS&&!m.end().isAfter(today)&&b.isAfter(today))));
    }
    public void saveCar(Integer id,String plate,String name,int seats,long rate){
        String p=required(plate,"Biển số",30).toUpperCase(Locale.ROOT),n=required(name,"Tên xe",100);
        require(seats>=2&&seats<=16,"Số chỗ phải từ 2 đến 16.");money(rate);require(rate>0,"Đơn giá phải lớn hơn 0.");
        commit(d->{require(d.cars.stream().noneMatch(x->x.plate().equalsIgnoreCase(p)&&(id==null||x.id()!=id)),"Biển số đã tồn tại.");
            int key=id==null?d.cars.stream().mapToInt(Car::id).max().orElse(0)+1:id;if(id!=null)d.car(id);
            d.cars.removeIf(x->x.id()==key);d.cars.add(new Car(key,p,n,seats,rate));});
    }
    public void deleteCar(int id){commit(d->{d.car(id);require(d.rentals.stream().noneMatch(x->x.carId()==id)&&d.maintenance.stream().noneMatch(x->x.carId()==id),"Xe đã có lịch sử, không thể xóa.");d.cars.removeIf(x->x.id()==id);});}
    public void saveCustomer(Integer id,String name,String phone,String license){
        String n=required(name,"Họ tên",100),p=required(phone,"Điện thoại",25),l=required(license,"Số GPLX",30);
        require(p.matches("[+0-9][0-9 .-]{7,24}"),"Số điện thoại không hợp lệ.");
        commit(d->{require(d.customers.stream().noneMatch(x->x.license().equalsIgnoreCase(l)&&(id==null||x.id()!=id)),"Số GPLX đã tồn tại.");
            int key=id==null?d.customers.stream().mapToInt(Customer::id).max().orElse(0)+1:id;if(id!=null)d.customer(id);
            d.customers.removeIf(x->x.id()==key);d.customers.add(new Customer(key,n,p,l));});
    }
    public void deleteCustomer(int id){commit(d->{d.customer(id);require(d.rentals.stream().noneMatch(x->x.customerId()==id),"Khách hàng đã có hợp đồng.");d.customers.removeIf(x->x.id()==id);});}
    public void book(int car,int customer,LocalDate start,LocalDate end,long deposit){
        range(start,end);require(!start.isBefore(LocalDate.now()),"Không thể đặt xe trong quá khứ.");money(deposit);
        commit(d->{Car c=d.car(car);d.customer(customer);require(available(d,car,start,end),"Xe đã được đặt hoặc đang bảo dưỡng trong khoảng này.");
            int key=d.rentals.stream().mapToInt(Rental::id).max().orElse(0)+1;
            require(deposit<=Math.multiplyExact(java.time.temporal.ChronoUnit.DAYS.between(start,end),c.rate()),"Tiền cọc không vượt tiền thuê dự kiến.");
            d.rentals.add(new Rental(key,car,customer,start,end,c.rate(),deposit,Status.BOOKED,null,0));});
    }
    private static void replace(Data d,Rental x){d.rentals.replaceAll(r->r.id()==x.id()?x:r);}
    public void pickup(int id){commit(d->{Rental r=d.rental(id);LocalDate today=LocalDate.now();
        require(r.status()==Status.BOOKED,"Chỉ giao xe cho hợp đồng đã đặt.");require(today.equals(r.start()),"Chỉ giao xe đúng ngày bắt đầu. Nếu đổi lịch, hãy hủy và đặt lại.");
        require(d.rentals.stream().noneMatch(x->x.id()!=id&&x.carId()==r.carId()&&x.status()==Status.ACTIVE),"Xe chưa được trả.");
        require(d.maintenance.stream().noneMatch(m->m.carId()==r.carId()&&(m.status()==MaintenanceStatus.IN_PROGRESS||(m.status()==MaintenanceStatus.PLANNED&&!today.isBefore(m.start())&&today.isBefore(m.end())))),"Xe đang bảo dưỡng hoặc chưa hoàn tất.");
        replace(d,new Rental(r.id(),r.carId(),r.customerId(),r.start(),r.end(),r.rate(),r.deposit(),Status.ACTIVE,null,0));});}
    public void cancel(int id){commit(d->{Rental r=d.rental(id);require(r.status()==Status.BOOKED,"Chỉ hủy hợp đồng chưa giao xe.");replace(d,new Rental(r.id(),r.carId(),r.customerId(),r.start(),r.end(),r.rate(),r.deposit(),Status.CANCELLED,null,0));});}
    public void returnCar(int id,LocalDate actual,long extra){money(extra);commit(d->{Rental r=d.rental(id);require(r.status()==Status.ACTIVE,"Chỉ nhận trả xe đang thuê.");require(actual!=null&&!actual.isBefore(r.start())&&!actual.isAfter(LocalDate.now()),"Ngày trả phải từ ngày giao tới hôm nay.");
        require(java.time.temporal.ChronoUnit.DAYS.between(r.start(),actual)<=3660,"Khoảng thời gian trả không hợp lệ.");
        replace(d,new Rental(r.id(),r.carId(),r.customerId(),r.start(),r.end(),r.rate(),r.deposit(),Status.RETURNED,actual,extra));});}
    public void schedule(int car,LocalDate start,LocalDate end,String desc){range(start,end);require(!start.isBefore(LocalDate.now()),"Không tạo lịch quá khứ.");String label=required(desc,"Nội dung",250);
        commit(d->{d.car(car);require(available(d,car,start,end),"Xe trùng lịch thuê hoặc bảo dưỡng.");
            d.maintenance.add(new Maintenance(d.maintenance.stream().mapToInt(Maintenance::id).max().orElse(0)+1,car,start,end,label,MaintenanceStatus.PLANNED));});}
    public void maintenanceStatus(int id,MaintenanceStatus target){commit(d->{Maintenance m=d.maintenance(id);LocalDate today=LocalDate.now();
        boolean valid=(m.status()==MaintenanceStatus.PLANNED&&(target==MaintenanceStatus.IN_PROGRESS||target==MaintenanceStatus.CANCELLED))||(m.status()==MaintenanceStatus.IN_PROGRESS&&target==MaintenanceStatus.DONE);
        require(valid,"Chuyển trạng thái không hợp lệ.");
        if(target==MaintenanceStatus.IN_PROGRESS){require(!today.isBefore(m.start())&&today.isBefore(m.end()),"Chỉ bắt đầu trong khoảng bảo dưỡng đã đặt.");
            require(d.rentals.stream().noneMatch(r->r.carId()==m.carId()&&r.status()==Status.ACTIVE),"Xe chưa được trả.");
            require(d.maintenance.stream().noneMatch(x->x.carId()==m.carId()&&x.status()==MaintenanceStatus.IN_PROGRESS),"Xe đang có lịch bảo dưỡng khác.");}
        d.maintenance.replaceAll(x->x.id()==id?new Maintenance(m.id(),m.carId(),m.start(),m.end(),m.description(),target):x);});}
    public String carState(int id,LocalDate today){
        if(data.rentals.stream().anyMatch(r->r.carId()==id&&r.status()==Status.ACTIVE))return "Đang thuê";
        if(data.maintenance.stream().anyMatch(m->m.carId()==id&&(m.status()==MaintenanceStatus.IN_PROGRESS||(m.status()==MaintenanceStatus.PLANNED&&!today.isBefore(m.start())&&today.isBefore(m.end())))))return "Bảo dưỡng";
        if(data.rentals.stream().anyMatch(r->r.carId()==id&&r.status()==Status.BOOKED&&!today.isBefore(r.start())&&today.isBefore(r.end())))return "Đã đặt";
        return "Sẵn sàng";
    }
    static Data seed(){
        Data d=new Data();LocalDate t=LocalDate.now();
        d.cars.addAll(List.of(new Car(1,"30K-123.45","Toyota Vios",5,650000),new Car(2,"30H-456.78","Hyundai Accent",5,700000),new Car(3,"30L-789.01","Mitsubishi Xpander",7,900000),new Car(4,"30M-135.79","Kia Sonet",5,800000),new Car(5,"30G-246.80","Toyota Fortuner",7,1250000),new Car(6,"30F-112.23","Honda City",5,750000)));
        d.customers.addAll(List.of(new Customer(1,"Nguyễn Văn An","0900000001","DEMO001"),new Customer(2,"Trần Minh Anh","0900000002","DEMO002"),new Customer(3,"Lê Thu Hà","0900000003","DEMO003")));
        d.rentals.addAll(List.of(new Rental(1,1,1,t.minusDays(1),t.plusDays(2),650000,500000,Status.ACTIVE,null,0),new Rental(2,2,2,t.plusDays(1),t.plusDays(3),700000,500000,Status.BOOKED,null,0),new Rental(3,3,3,t.minusDays(4),t.minusDays(2),900000,700000,Status.RETURNED,t.minusDays(2),100000)));
        d.maintenance.add(new Maintenance(1,4,t,t.plusDays(2),"Thay dầu, kiểm tra lốp và phanh",MaintenanceStatus.IN_PROGRESS));
        return d;
    }
}
