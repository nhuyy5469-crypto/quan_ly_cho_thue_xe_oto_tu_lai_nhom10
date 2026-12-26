package vn.autorent;

import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import static vn.autorent.Model.*;

public final class SmokeTest {
    static int tests=0;
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("PASS "+(++tests)+" "+s);}
    static void reject(Runnable action,String s){try{action.run();throw new AssertionError("Expected rejection: "+s);}catch(IllegalArgumentException expected){check(true,s);}}
    static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container d)layout(d);}
    public static void main(String[] args)throws Exception{
        Path path=Files.createTempDirectory("autorent-test").resolve("test.tsv");
        RentalService service=new RentalService(new FileRepository(path));LocalDate t=LocalDate.now();
        check(service.snapshot().cars.size()==6,"Dữ liệu mẫu 6 xe");
        check(RentalService.overlaps(t,t.plusDays(2),t.plusDays(1),t.plusDays(3)),"Khoảng giao nhau");
        check(!RentalService.overlaps(t,t.plusDays(2),t.plusDays(2),t.plusDays(3)),"Hai lịch kề ngày không trùng");
        reject(()->service.saveCar(null,"30K-123.45","Trùng",5,100),"Biển số trùng");
        reject(()->service.saveCar(null,"TEST","Xe",0,100),"Số chỗ không hợp lệ");
        reject(()->service.saveCustomer(null,"A","123","D"),"SĐT không hợp lệ");
        reject(()->service.saveCustomer(null,"A","0901234567","DEMO001"),"GPLX trùng");
        reject(()->service.book(1,1,t,t.plusDays(1),0),"Chặn lịch thuê trùng");
        reject(()->service.book(4,1,t,t.plusDays(1),0),"Chặn lịch bảo dưỡng trùng");
        reject(()->service.book(6,1,t,t,0),"Ngày kết thúc không hợp lệ");
        reject(()->service.book(6,1,t.minusDays(1),t.plusDays(1),0),"Đặt trong quá khứ");
        reject(()->service.book(6,1,t,t.plusDays(1),999999),"Tiền cọc vượt dự kiến");
        service.book(6,1,t,t.plusDays(1),200000);
        Rental r=service.snapshot().rentals.getLast();
        check(r.plannedTotal()==750000,"Tổng tiền 1 ngày");
        service.saveCar(6,"30F-112.23","Honda City",5,800000);
        check(service.snapshot().rental(r.id()).rate()==750000,"Đơn giá hợp đồng không đổi");
        service.pickup(r.id());
        check(service.snapshot().rental(r.id()).status()==Status.ACTIVE,"Giao xe");
        reject(()->service.cancel(r.id()),"Không hủy hợp đồng đã giao");
        service.returnCar(r.id(),t,100000);
        Rental closed=service.snapshot().rental(r.id());
        check(closed.finalTotal()==850000,"Trả cùng ngày + phụ phí");
        check(closed.finalTotal()-closed.deposit()==650000,"Khấu trừ cọc");
        reject(()->service.deleteCar(6),"Bảo toàn lịch sử xe");
        reject(()->service.deleteCustomer(1),"Bảo toàn lịch sử khách");
        service.book(5,2,t.plusDays(2),t.plusDays(4),0);
        int reservation=service.snapshot().rentals.getLast().id();
        reject(()->service.schedule(5,t.plusDays(3),t.plusDays(4),"Sửa"),"Bảo dưỡng không chồng lịch thuê");
        service.cancel(reservation);
        check(service.available(5,t.plusDays(2),t.plusDays(4)),"Hủy hợp đồng giải phóng lịch");
        service.schedule(5,t,t.plusDays(1),"Bảo dưỡng");
        int m=service.snapshot().maintenance.getLast().id();
        service.maintenanceStatus(m,MaintenanceStatus.IN_PROGRESS);
        check(service.carState(5,t).equals("Bảo dưỡng"),"Trạng thái bảo dưỡng");
        service.maintenanceStatus(m,MaintenanceStatus.DONE);
        check(service.available(5,t,t.plusDays(1)),"Hoàn tất bảo dưỡng giải phóng xe");
        RentalService reload=new RentalService(new FileRepository(path));
        check(reload.snapshot().rental(r.id()).equals(closed),"Đọc lại hợp đồng đã lưu");
        check(reload.snapshot().car(6).rate()==800000,"Đọc lại đơn giá xe đã sửa");
        check(MainView.csv("A\"B").equals("\"A\"\"B\""),"Escape CSV");
        check(MainView.csv("=1+1").equals("\"'=1+1\""),"Chặn công thức CSV");
        Rental late=new Rental(99,1,1,t.minusDays(4),t.minusDays(2),500000,0,Status.RETURNED,t,50000);
        check(late.finalTotal()==2050000,"Tính tiền trả trễ 4 ngày");
        Path out=Path.of(args.length>0?args[0]:"docs/screens");Files.createDirectories(out);
        SwingUtilities.invokeAndWait(()->{
            try {
                RentalService sample=new RentalService(new FileRepository(Files.createTempDirectory("autorent-ui").resolve("demo.tsv")));
                MainView view=new MainView(sample,"admin");
                String[] pages={"Tổng quan","Quản lý ô tô","Khách hàng","Đặt xe & hợp đồng","Lịch bảo dưỡng","Báo cáo"};
                for(int i=0;i<pages.length;i++){view.showPage(pages[i]);view.setSize(1250,780);layout(view);BufferedImage image=new BufferedImage(1250,780,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();view.printAll(g);g.dispose();ImageIO.write(image,"png",out.resolve("screen-"+(i+1)+".png").toFile());}
                check(view.nav.size()==6,"Khởi tạo và render 6 màn hình Swing");
                check(new MainView(sample,"staff").nav.size()==5,"Nhân viên không có quyền báo cáo");
            }catch(Exception e){throw new RuntimeException(e);}
        });
        System.out.println("ALL "+tests+" CHECKS PASSED");
    }
}
