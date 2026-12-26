package vn.autorent;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import java.util.function.*;
import static vn.autorent.Model.*;

final class MainView extends JPanel {
    static final Color BG=new Color(242,246,250), NAV=new Color(19,36,56), BLUE=new Color(13,102,117), INK=new Color(25,43,62), MUTED=new Color(92,111,130);
    static final Font NORMAL=new Font("Dialog",Font.PLAIN,14), BOLD=new Font("Dialog",Font.BOLD,14);
    static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/uuuu");
    final RentalService service; final String role; final JPanel body=new JPanel(new BorderLayout(0,16));
    final Map<String,JButton> nav=new LinkedHashMap<>(); String active="Tổng quan";
    MainView(RentalService service,String role){
        super(new BorderLayout());this.service=service;this.role=role;setBackground(BG);
        JPanel sidebar=new JPanel();sidebar.setBackground(NAV);sidebar.setPreferredSize(new Dimension(218,0));sidebar.setLayout(new BoxLayout(sidebar,BoxLayout.Y_AXIS));sidebar.setBorder(new EmptyBorder(30,16,20,16));
        JLabel brand=label("AutoRent",27,true,Color.WHITE);brand.setAlignmentX(LEFT_ALIGNMENT);sidebar.add(brand);
        JLabel sub=label("QUẢN LÝ XE TỰ LÁI",11,true,new Color(154,186,203));sub.setAlignmentX(LEFT_ALIGNMENT);sidebar.add(sub);sidebar.add(Box.createVerticalStrut(34));
        for(String name:List.of("Tổng quan","Quản lý ô tô","Khách hàng","Đặt xe & hợp đồng","Lịch bảo dưỡng","Báo cáo")){
            if(name.equals("Báo cáo")&&!role.equals("admin"))continue;
            JButton b=new JButton(name);b.setFont(BOLD);b.setHorizontalAlignment(SwingConstants.LEFT);b.setForeground(Color.WHITE);b.setBackground(NAV);b.setFocusPainted(false);b.setOpaque(true);b.setBorder(new EmptyBorder(13,12,13,8));b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));b.setAlignmentX(LEFT_ALIGNMENT);b.addActionListener(e->showPage(name));nav.put(name,b);sidebar.add(b);sidebar.add(Box.createVerticalStrut(5));
        }
        sidebar.add(Box.createVerticalGlue());JLabel user=label(role.equals("admin")?"Quản trị viên":"Nhân viên",14,true,Color.WHITE);user.setAlignmentX(LEFT_ALIGNMENT);sidebar.add(user);
        JLabel status=label("Dữ liệu cục bộ / JDBC",11,false,new Color(154,186,203));status.setAlignmentX(LEFT_ALIGNMENT);sidebar.add(status);
        add(sidebar,BorderLayout.WEST);body.setBackground(BG);body.setBorder(new EmptyBorder(24,26,20,26));add(body,BorderLayout.CENTER);showPage(active);
    }
    static JLabel label(String s,int size,boolean bold,Color color){JLabel l=new JLabel(s);l.setFont(new Font("Dialog",bold?Font.BOLD:Font.PLAIN,size));l.setForeground(color);return l;}
    static String money(long x){return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(x)+" đ";}
    static String date(LocalDate x){return x==null?"—":DATE.format(x);}
    static String status(Status s){return switch(s){case BOOKED->"Đã đặt";case ACTIVE->"Đang thuê";case RETURNED->"Đã trả";case CANCELLED->"Đã hủy";};}
    static String status(MaintenanceStatus s){return switch(s){case PLANNED->"Chờ bảo dưỡng";case IN_PROGRESS->"Đang bảo dưỡng";case DONE->"Hoàn tất";case CANCELLED->"Đã hủy";};}
    void showPage(String page){
        active=page;nav.forEach((name,b)->b.setBackground(name.equals(page)?BLUE:NAV));
        body.removeAll();JPanel head=new JPanel(new BorderLayout());head.setOpaque(false);JLabel title=label(page,29,true,INK);head.add(title,BorderLayout.WEST);head.add(label(date(LocalDate.now()),13,false,MUTED),BorderLayout.EAST);body.add(head,BorderLayout.NORTH);
        JPanel center=switch(page){case "Quản lý ô tô"->cars();case "Khách hàng"->customers();case "Đặt xe & hợp đồng"->rentals();case "Lịch bảo dưỡng"->maintenance();case "Báo cáo"->reports();default->dashboard();};
        body.add(center,BorderLayout.CENTER);body.add(label(service.storageLabel(),12,false,MUTED),BorderLayout.SOUTH);body.revalidate();body.repaint();
    }
    void refresh(){showPage(active);}
    static JPanel panel(){JPanel p=new JPanel(new BorderLayout(10,10));p.setBackground(Color.WHITE);p.setBorder(new CompoundBorder(new LineBorder(new Color(221,229,237)),new EmptyBorder(16,16,16,16)));return p;}
    static JPanel stack(){JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    static JButton button(String text,boolean primary,Runnable run){JButton b=new JButton(text);b.setFont(BOLD);b.setMargin(new Insets(8,14,8,14));b.setBackground(primary?BLUE:Color.WHITE);b.setForeground(primary?Color.WHITE:INK);b.setOpaque(true);b.setFocusPainted(false);b.addActionListener(e->run.run());return b;}
    void safe(Runnable r){try{r.run();}catch(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Không thể thực hiện",JOptionPane.WARNING_MESSAGE);}}
    void change(Runnable r){safe(()->{r.run();refresh();});}
    boolean confirm(String m){return JOptionPane.showConfirmDialog(this,m,"Xác nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    static JTable table(String[] columns,List<Object[]> rows){
        DefaultTableModel model=new DefaultTableModel(columns,0){public boolean isCellEditable(int a,int b){return false;} public Class<?> getColumnClass(int i){return i==0?Integer.class:Object.class;}};
        rows.forEach(model::addRow);JTable t=new JTable(model);t.setFont(NORMAL);t.setRowHeight(37);t.setShowVerticalLines(false);t.setGridColor(new Color(231,237,243));t.setSelectionBackground(new Color(213,238,241));t.setSelectionForeground(INK);t.setForeground(INK);t.setAutoCreateRowSorter(true);t.setFillsViewportHeight(true);t.setBackground(Color.WHITE);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(BOLD);t.getTableHeader().setPreferredSize(new Dimension(0,38));t.getColumnModel().getColumn(0).setMaxWidth(64);
        DefaultTableCellRenderer render=new DefaultTableCellRenderer(){@Override public Component getTableCellRendererComponent(JTable a,Object v,boolean selected,boolean focus,int r,int c){super.getTableCellRendererComponent(a,v,selected,focus,r,c);setBorder(new EmptyBorder(0,8,0,8));if(!selected){setBackground(r%2==0?Color.WHITE:new Color(247,250,252));setForeground(INK);if(List.of("Đang thuê","Đang bảo dưỡng","Quá hạn").contains(String.valueOf(v)))setForeground(new Color(169,78,23));if(List.of("Đã trả","Sẵn sàng","Hoàn tất").contains(String.valueOf(v)))setForeground(new Color(16,119,86));}return this;}};
        t.setDefaultRenderer(Object.class,render);return t;
    }
    static JScrollPane scrollTable(JTable t){JScrollPane pane=new JScrollPane(t);pane.setColumnHeaderView(t.getTableHeader());pane.getViewport().setBackground(Color.WHITE);return pane;}
    int selected(JTable t){if(t.getSelectedRow()<0)throw new IllegalArgumentException("Hãy chọn một dòng trong bảng.");return (Integer)t.getModel().getValueAt(t.convertRowIndexToModel(t.getSelectedRow()),0);}
    JPanel listing(String hint,JTable t,JButton... buttons){
        JPanel p=panel();JPanel top=new JPanel(new BorderLayout(10,10));top.setOpaque(false);
        JTextField search=new JTextField();search.setFont(NORMAL);search.setPreferredSize(new Dimension(240,35));search.setToolTipText("Tìm kiếm trong bảng");
        JPanel searchBox=new JPanel(new BorderLayout(6,0));searchBox.setOpaque(false);searchBox.add(label("Tìm kiếm",12,true,MUTED),BorderLayout.WEST);searchBox.add(search);top.add(searchBox,BorderLayout.NORTH);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,5,0));actions.setOpaque(false);for(JButton b:buttons)actions.add(b);top.add(actions,BorderLayout.SOUTH);
        p.add(top,BorderLayout.NORTH);p.add(scrollTable(t),BorderLayout.CENTER);p.add(label(hint,12,false,MUTED),BorderLayout.SOUTH);
        search.getDocument().addDocumentListener(new DocumentListener(){void filter(){String q=search.getText().trim();((TableRowSorter<?>)t.getRowSorter()).setRowFilter(q.isEmpty()?null:RowFilter.regexFilter("(?iu)"+java.util.regex.Pattern.quote(q)));}public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}});
        return p;
    }
    JPanel metric(String title,String value,String detail){JPanel p=panel();JPanel s=stack();s.add(label(title,13,true,MUTED));s.add(Box.createVerticalStrut(8));s.add(label(value,27,true,INK));s.add(Box.createVerticalStrut(5));s.add(label(detail,12,false,MUTED));p.add(s);return p;}
    JPanel dashboard(){
        Data d=service.snapshot();LocalDate today=LocalDate.now();JPanel p=new JPanel(new BorderLayout(0,16));p.setOpaque(false);JPanel metrics=new JPanel(new GridLayout(1,4,12,0));metrics.setOpaque(false);
        long ready=d.cars.stream().filter(c->service.carState(c.id(),today).equals("Sẵn sàng")).count(),activeCount=d.rentals.stream().filter(r->r.status()==Status.ACTIVE).count(),booked=d.rentals.stream().filter(r->r.status()==Status.BOOKED).count();
        metrics.add(metric("Tổng số xe",""+d.cars.size(),"Đội xe quản lý"));metrics.add(metric("Sẵn sàng hôm nay",""+ready,"Chưa giao / bảo dưỡng"));metrics.add(metric("Đang cho thuê",""+activeCount,"Đã giao xe"));metrics.add(metric("Đã đặt",""+booked,"Chờ giao xe"));p.add(metrics,BorderLayout.NORTH);
        List<Object[]> rows=new ArrayList<>();for(Rental r:d.rentals)if(RentalService.open(r))rows.add(new Object[]{r.id(),d.car(r.carId()).plate(),d.customer(r.customerId()).name(),date(r.start()),date(r.end()),r.status()==Status.ACTIVE&&!r.end().isAfter(today)?"Quá hạn":status(r.status())});
        JTable t=table(new String[]{"Mã","Biển số","Khách hàng","Ngày giao","Ngày trả dự kiến","Trạng thái"},rows);
        JPanel center=panel();center.add(label("Lịch giao và trả xe",18,true,INK),BorderLayout.NORTH);center.add(scrollTable(t));center.add(button("Mở danh sách hợp đồng",true,()->showPage("Đặt xe & hợp đồng")),BorderLayout.SOUTH);p.add(center);
        return p;
    }
    JPanel cars(){
        Data d=service.snapshot();List<Object[]> rows=new ArrayList<>();d.cars.forEach(x->rows.add(new Object[]{x.id(),x.plate(),x.name(),x.seats(),money(x.rate()),service.carState(x.id(),LocalDate.now())}));
        JTable t=table(new String[]{"Mã","Biển số","Tên xe","Số chỗ","Giá / ngày","Trạng thái hôm nay"},rows);
        JButton add=button("Thêm xe",true,()->safe(()->carForm(null))),edit=button("Sửa",false,()->safe(()->carForm(d.car(selected(t))))),del=button("Xóa",false,()->safe(()->{int id=selected(t);if(confirm("Xóa xe đã chọn?"))change(()->service.deleteCar(id));}));
        return listing("Xe đã phát sinh giao dịch không thể xóa.",t,role.equals("admin")?new JButton[]{add,edit,del}:new JButton[]{add,edit});
    }
    void carForm(Car c){JTextField plate=field(c==null?"":c.plate()),name=field(c==null?"":c.name()),seats=field(c==null?"5":c.seats()),rate=field(c==null?"650000":c.rate());
        dialog(c==null?"Thêm xe":"Sửa xe",form("Biển số",plate,"Tên xe",name,"Số chỗ",seats,"Giá thuê / ngày (VNĐ)",rate),()->service.saveCar(c==null?null:c.id(),plate.getText(),name.getText(),integer(seats),number(rate)));}
    JPanel customers(){
        Data d=service.snapshot();List<Object[]> rows=new ArrayList<>();d.customers.forEach(x->rows.add(new Object[]{x.id(),x.name(),x.phone(),x.license()}));
        JTable t=table(new String[]{"Mã","Họ và tên","Điện thoại","Số GPLX"},rows);
        JButton add=button("Thêm khách",true,()->safe(()->customerForm(null))),edit=button("Sửa",false,()->safe(()->customerForm(d.customer(selected(t))))),del=button("Xóa",false,()->safe(()->{int id=selected(t);if(confirm("Xóa khách hàng đã chọn?"))change(()->service.deleteCustomer(id));}));
        return listing("Dữ liệu mẫu chỉ sử dụng thông tin giả lập.",t,role.equals("admin")?new JButton[]{add,edit,del}:new JButton[]{add,edit});
    }
    void customerForm(Customer c){JTextField name=field(c==null?"":c.name()),phone=field(c==null?"":c.phone()),license=field(c==null?"":c.license());
        dialog(c==null?"Thêm khách hàng":"Sửa khách hàng",form("Họ và tên",name,"Điện thoại",phone,"Số giấy phép lái xe",license),()->service.saveCustomer(c==null?null:c.id(),name.getText(),phone.getText(),license.getText()));}
    JPanel rentals(){
        Data d=service.snapshot();List<Object[]> rows=new ArrayList<>();d.rentals.forEach(r->rows.add(new Object[]{r.id(),d.car(r.carId()).plate(),d.customer(r.customerId()).name(),date(r.start()),date(r.end()),money(r.deposit()),money(r.status()==Status.RETURNED?r.finalTotal():r.plannedTotal()),status(r.status())}));
        JTable t=table(new String[]{"Mã","Xe","Khách hàng","Ngày nhận","Ngày trả","Cọc","Tổng tiền","Trạng thái"},rows);
        return listing("Thuê theo ngày; ngày kết thúc không tính thêm nếu trả đúng ngày. Chọn Chi tiết để xem hợp đồng.",t,
            button("Đặt xe",true,()->safe(this::bookingForm)),button("Giao xe",false,()->safe(()->{int id=selected(t);if(confirm("Xác nhận đã giao xe?"))change(()->service.pickup(id));})),
            button("Trả xe",false,()->safe(()->returnForm(d.rental(selected(t))))),button("Hủy",false,()->safe(()->{int id=selected(t);if(confirm("Hủy hợp đồng và hoàn cọc theo thỏa thuận ngoài hệ thống?"))change(()->service.cancel(id));})),
            button("Chi tiết",false,()->safe(()->details(d.rental(selected(t))))));
    }
    record Choice(int id,String label){public String toString(){return label;}}
    JComboBox<Choice> carChoices(Data d){return new JComboBox<>(d.cars.stream().map(c->new Choice(c.id(),c.plate()+" · "+c.name())).toArray(Choice[]::new));}
    JComboBox<Choice> customersChoices(Data d){return new JComboBox<>(d.customers.stream().map(c->new Choice(c.id(),c.name()+" · "+c.phone())).toArray(Choice[]::new));}
    static int choice(JComboBox<Choice> c){Choice x=(Choice)c.getSelectedItem();if(x==null)throw new IllegalArgumentException("Chưa chọn dữ liệu.");return x.id();}
    void bookingForm(){
        Data d=service.snapshot();RentalService.require(!d.cars.isEmpty()&&!d.customers.isEmpty(),"Cần có ít nhất một xe và một khách hàng.");
        JComboBox<Choice> car=carChoices(d), customer=customersChoices(d);JTextField start=field(LocalDate.now()),end=field(LocalDate.now().plusDays(1)),deposit=field("0");JLabel price=label(" ",14,true,BLUE);
        Runnable update=()->{try{LocalDate a=parseDate(start),b=parseDate(end);long total=Math.multiplyExact(java.time.temporal.ChronoUnit.DAYS.between(a,b),d.car(choice(car)).rate());price.setText((service.available(choice(car),a,b)?"Còn trống · ":"Trùng lịch · ")+money(total));}catch(Exception e){price.setText("Nhập ngày theo yyyy-MM-dd");}};
        car.addActionListener(e->update.run());listen(start,update);listen(end,update);update.run();
        dialog("Tạo hợp đồng thuê",form("Xe",car,"Khách hàng",customer,"Ngày nhận (yyyy-MM-dd)",start,"Ngày trả (yyyy-MM-dd)",end,"Tiền cọc (VNĐ)",deposit,"Dự kiến",price),()->service.book(choice(car),choice(customer),parseDate(start),parseDate(end),number(deposit)));
    }
    static void listen(JTextField f,Runnable r){f.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){r.run();}public void removeUpdate(DocumentEvent e){r.run();}public void changedUpdate(DocumentEvent e){r.run();}});}
    void returnForm(Rental r){
        RentalService.require(r.status()==Status.ACTIVE,"Hợp đồng chưa giao hoặc đã hoàn tất.");JTextField actual=field(LocalDate.now()),extra=field("0");JLabel price=label(" ",14,true,BLUE),balance=label(" ",14,true,BLUE);
        Runnable calc=()->{try{long days=Math.max(1,java.time.temporal.ChronoUnit.DAYS.between(r.start(),parseDate(actual)));long total=Math.addExact(Math.multiplyExact(days,r.rate()),number(extra));price.setText(money(total));long rest=total-r.deposit();balance.setText(rest<0?"Hoàn lại "+money(-rest):"Thu thêm "+money(rest));}catch(Exception e){price.setText("—");balance.setText("—");}};
        listen(actual,calc);listen(extra,calc);calc.run();
        dialog("Nhận trả xe",form("Ngày trả thực tế",actual,"Phụ phí (VNĐ)",extra,"Tổng chi phí",price,"Sau khấu trừ cọc",balance),()->service.returnCar(r.id(),parseDate(actual),number(extra)));
    }
    void details(Rental r){
        Data d=service.snapshot();String summary="HỢP ĐỒNG THUÊ XE #"+r.id()+"\n\nXe: "+d.car(r.carId()).plate()+" · "+d.car(r.carId()).name()+"\nKhách hàng: "+d.customer(r.customerId()).name()+"\nNgày nhận: "+date(r.start())+"\nNgày trả dự kiến: "+date(r.end())+"\nNgày trả thực tế: "+date(r.actualEnd())+"\nĐơn giá chốt: "+money(r.rate())+"\nTiền cọc: "+money(r.deposit())+"\nTrạng thái: "+status(r.status())+"\nTổng dự kiến: "+money(r.plannedTotal());
        if(r.status()==Status.RETURNED){long balance=r.finalTotal()-r.deposit();summary+="\nPhụ phí: "+money(r.extra())+"\nTổng thực tế: "+money(r.finalTotal())+"\n"+(balance<0?"Hoàn lại: "+money(-balance):"Còn phải thu: "+money(balance));}
        if(r.status()==Status.CANCELLED)summary+="\nHủy hợp đồng; tiền cọc hoàn ngoài hệ thống.";
        JTextArea a=new JTextArea(summary,16,40);a.setFont(NORMAL);a.setEditable(false);a.setLineWrap(true);JOptionPane.showMessageDialog(this,new JScrollPane(a),"Chi tiết hợp đồng",JOptionPane.PLAIN_MESSAGE);
    }
    JPanel maintenance(){
        Data d=service.snapshot();List<Object[]> rows=new ArrayList<>();d.maintenance.forEach(m->rows.add(new Object[]{m.id(),d.car(m.carId()).plate(),date(m.start()),date(m.end()),m.description(),status(m.status())}));
        JTable t=table(new String[]{"Mã","Xe","Bắt đầu","Kết thúc","Nội dung","Trạng thái"},rows);
        return listing("Lịch đang thực hiện hoặc đã lên kế hoạch có thể chặn đặt thuê xe.",t,
            button("Tạo lịch",true,()->safe(this::maintenanceForm)),
            button("Bắt đầu",false,()->safe(()->change(()->service.maintenanceStatus(selected(t),MaintenanceStatus.IN_PROGRESS)))),
            button("Hoàn tất",false,()->safe(()->change(()->service.maintenanceStatus(selected(t),MaintenanceStatus.DONE)))),
            button("Hủy",false,()->safe(()->{int id=selected(t);if(confirm("Hủy lịch bảo dưỡng?"))change(()->service.maintenanceStatus(id,MaintenanceStatus.CANCELLED));})));
    }
    void maintenanceForm(){Data d=service.snapshot();RentalService.require(!d.cars.isEmpty(),"Chưa có xe.");JComboBox<Choice> car=carChoices(d);JTextField start=field(LocalDate.now()),end=field(LocalDate.now().plusDays(1)),desc=field("");
        dialog("Lên lịch bảo dưỡng",form("Xe",car,"Bắt đầu (yyyy-MM-dd)",start,"Kết thúc (yyyy-MM-dd)",end,"Nội dung",desc),()->service.schedule(choice(car),parseDate(start),parseDate(end),desc.getText()));}
    JPanel reports(){
        Data d=service.snapshot();List<Rental> done=d.rentals.stream().filter(r->r.status()==Status.RETURNED).toList();
        long month=done.stream().filter(r->YearMonth.from(r.actualEnd()).equals(YearMonth.now())).mapToLong(Rental::finalTotal).sum(),total=done.stream().mapToLong(Rental::finalTotal).sum();
        JPanel p=new JPanel(new BorderLayout(0,14));p.setOpaque(false);JPanel ms=new JPanel(new GridLayout(1,3,12,0));ms.setOpaque(false);ms.add(metric("Doanh thu tháng",money(month),"Theo ngày trả thực tế"));ms.add(metric("Doanh thu toàn kỳ",money(total),"Hợp đồng đã trả"));ms.add(metric("Hợp đồng hoàn tất",""+done.size(),"Không tính hợp đồng hủy"));p.add(ms,BorderLayout.NORTH);
        List<Object[]> rows=new ArrayList<>();for(Rental r:done)rows.add(new Object[]{r.id(),d.car(r.carId()).plate(),d.customer(r.customerId()).name(),date(r.actualEnd()),money(r.deposit()),money(r.finalTotal())});
        JTable t=table(new String[]{"Mã","Xe","Khách hàng","Ngày trả","Cọc","Doanh thu"},rows);
        p.add(listing("Doanh thu phát sinh, không phải số tiền thực tế đã đối soát ngân hàng.",t,button("Xuất CSV",true,()->safe(()->export(done,d)))));return p;
    }
    static String csv(Object v){String s=String.valueOf(v);if(!s.isEmpty()&&"=+-@\t\r".indexOf(s.charAt(0))>=0)s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
    void export(List<Rental> done,Data d){JFileChooser fc=new JFileChooser();fc.setSelectedFile(new java.io.File("bao_cao_doanh_thu.csv"));if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;Path path=fc.getSelectedFile().toPath();if(Files.exists(path)&&!confirm("Ghi đè tệp đã tồn tại?"))return;
        List<String> rows=new ArrayList<>();rows.add("\uFEFFMã hợp đồng,Biển số,Khách hàng,Ngày trả,Tiền cọc,Doanh thu");for(Rental r:done)rows.add(String.join(",",csv(r.id()),csv(d.car(r.carId()).plate()),csv(d.customer(r.customerId()).name()),csv(r.actualEnd()),csv(r.deposit()),csv(r.finalTotal())));
        try{Files.write(path,rows,StandardCharsets.UTF_8);JOptionPane.showMessageDialog(this,"Đã xuất báo cáo.");}catch(Exception e){throw new IllegalStateException(e.getMessage(),e);}
    }
    static JTextField field(Object value){JTextField f=new JTextField(String.valueOf(value),22);f.setFont(NORMAL);return f;}
    static long number(JTextField f){try{return Long.parseLong(f.getText().trim());}catch(NumberFormatException e){throw new IllegalArgumentException("Vui lòng nhập số nguyên, không có dấu phân cách.");}}
    static int integer(JTextField f){try{return Integer.parseInt(f.getText().trim());}catch(NumberFormatException e){throw new IllegalArgumentException("Vui lòng nhập số nguyên hợp lệ.");}}
    static LocalDate parseDate(JTextField f){try{return LocalDate.parse(f.getText().trim());}catch(Exception e){throw new IllegalArgumentException("Ngày phải đúng định dạng yyyy-MM-dd.");}}
    static JPanel form(Object... pairs){JPanel p=new JPanel(new GridBagLayout());GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(6,6,6,6);g.anchor=GridBagConstraints.WEST;for(int i=0;i<pairs.length;i+=2){g.gridx=0;g.gridy=i/2;g.weightx=0;g.fill=GridBagConstraints.NONE;p.add(label((String)pairs[i],13,true,INK),g);g.gridx=1;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;p.add((Component)pairs[i+1],g);}return p;}
    void dialog(String title,JPanel content,Runnable save){while(JOptionPane.showConfirmDialog(this,content,title,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){try{save.run();refresh();return;}catch(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Kiểm tra dữ liệu",JOptionPane.WARNING_MESSAGE);}}}
}
