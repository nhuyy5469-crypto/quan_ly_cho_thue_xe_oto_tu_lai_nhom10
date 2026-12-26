package vn.autorent;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import static vn.autorent.Model.*;

interface Repository {
    Data load() throws Exception;
    void save(Data data) throws Exception;
    String label();
}
final class FileRepository implements Repository {
    private final Path path;
    FileRepository(Path path){this.path=path;}
    public String label(){return "File I/O · "+path.getFileName();}
    private static String enc(String s){return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));}
    private static String dec(String s){return new String(Base64.getDecoder().decode(s),StandardCharsets.UTF_8);}
    static LocalDate date(String s){return s.isEmpty()?null:LocalDate.parse(s);}
    public Data load() throws IOException {
        if (!Files.exists(path)) return null;
        Data d=new Data();
        List<String> lines=Files.readAllLines(path,StandardCharsets.UTF_8);
        if(lines.isEmpty()||!lines.get(0).equals("AUTORENT-1"))throw new IOException("Dữ liệu không đúng định dạng.");
        try {
            for(String line:lines.subList(1,lines.size())){
                if(line.isBlank()) continue;
                String[] a=line.split("\t",-1); int id=Integer.parseInt(a[1]);
                switch(a[0]){
                    case "C" -> d.cars.add(new Car(id,dec(a[2]),dec(a[3]),Integer.parseInt(a[4]),Long.parseLong(a[5])));
                    case "K" -> d.customers.add(new Customer(id,dec(a[2]),dec(a[3]),dec(a[4])));
                    case "R" -> d.rentals.add(new Rental(id,Integer.parseInt(a[2]),Integer.parseInt(a[3]),date(a[4]),date(a[5]),Long.parseLong(a[6]),Long.parseLong(a[7]),Status.valueOf(a[8]),date(a[9]),Long.parseLong(a[10])));
                    case "M" -> d.maintenance.add(new Maintenance(id,Integer.parseInt(a[2]),date(a[3]),date(a[4]),dec(a[5]),MaintenanceStatus.valueOf(a[6])));
                    default -> throw new IOException("Loại bản ghi không hợp lệ.");
                }
            }
        } catch(RuntimeException e){throw new IOException("Tệp dữ liệu bị lỗi; không ghi đè.",e);}
        return d;
    }
    private static String line(Object... a){return String.join("\t",Arrays.stream(a).map(x->x==null?"":x.toString()).toList());}
    public void save(Data d) throws IOException {
        Path target=path.toAbsolutePath(); Files.createDirectories(target.getParent());
        List<String> lines=new ArrayList<>(); lines.add("AUTORENT-1");
        for(Car x:d.cars) lines.add(line("C",x.id(),enc(x.plate()),enc(x.name()),x.seats(),x.rate()));
        for(Customer x:d.customers) lines.add(line("K",x.id(),enc(x.name()),enc(x.phone()),enc(x.license())));
        for(Rental x:d.rentals) lines.add(line("R",x.id(),x.carId(),x.customerId(),x.start(),x.end(),x.rate(),x.deposit(),x.status(),x.actualEnd(),x.extra()));
        for(Maintenance x:d.maintenance) lines.add(line("M",x.id(),x.carId(),x.start(),x.end(),enc(x.description()),x.status()));
        Path tmp=Files.createTempFile(target.getParent(),"autorent-", ".tmp");
        try {
            Files.write(tmp,lines,StandardCharsets.UTF_8);
            try{Files.move(tmp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,target,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}
    }
}
final class JdbcRepository implements Repository {
    private final String url,user,password;
    JdbcRepository(String url,String user,String password){this.url=url;this.user=user;this.password=password;}
    private Connection connect() throws SQLException {return DriverManager.getConnection(url,user,password);}
    public String label(){return "MySQL · JDBC";}
    private static LocalDate date(ResultSet r,String col) throws SQLException {java.sql.Date v=r.getDate(col);return v==null?null:v.toLocalDate();}
    public Data load() throws SQLException {
        Data d=new Data();
        try(Connection c=connect(); Statement s=c.createStatement()){
            try(ResultSet r=s.executeQuery("SELECT * FROM cars ORDER BY id")){while(r.next())d.cars.add(new Car(r.getInt("id"),r.getString("plate"),r.getString("name"),r.getInt("seats"),r.getLong("rate")));}
            try(ResultSet r=s.executeQuery("SELECT * FROM customers ORDER BY id")){while(r.next())d.customers.add(new Customer(r.getInt("id"),r.getString("name"),r.getString("phone"),r.getString("license")));}
            try(ResultSet r=s.executeQuery("SELECT * FROM rentals ORDER BY id")){while(r.next())d.rentals.add(new Rental(r.getInt("id"),r.getInt("car_id"),r.getInt("customer_id"),date(r,"start_date"),date(r,"end_date"),r.getLong("rate"),r.getLong("deposit"),Status.valueOf(r.getString("status")),date(r,"actual_end"),r.getLong("extra")));}
            try(ResultSet r=s.executeQuery("SELECT * FROM maintenance ORDER BY id")){while(r.next())d.maintenance.add(new Maintenance(r.getInt("id"),r.getInt("car_id"),date(r,"start_date"),date(r,"end_date"),r.getString("description"),MaintenanceStatus.valueOf(r.getString("status"))));}
            try(ResultSet r=s.executeQuery("SELECT initialized FROM app_meta WHERE id=1")){if(!r.next())return null;}
        }
        return d;
    }
    private static void insert(Connection c,String sql,Object... values) throws SQLException {
        try(PreparedStatement p=c.prepareStatement(sql)){
            for(int i=0;i<values.length;i++){Object v=values[i]; if(v instanceof LocalDate dt)p.setDate(i+1,java.sql.Date.valueOf(dt));else if(v==null)p.setNull(i+1,Types.DATE);else p.setObject(i+1,v);}
            p.executeUpdate();
        }
    }
    // Single-user demo: persist an entire consistent snapshot in one transaction.
    public void save(Data d) throws SQLException {
        try(Connection c=connect()){
            c.setAutoCommit(false);
            try(Statement s=c.createStatement()){
                for(String table:List.of("rentals","maintenance","customers","cars","app_meta"))s.executeUpdate("DELETE FROM "+table);
                for(Car x:d.cars)insert(c,"INSERT INTO cars VALUES (?,?,?,?,?)",x.id(),x.plate(),x.name(),x.seats(),x.rate());
                for(Customer x:d.customers)insert(c,"INSERT INTO customers VALUES (?,?,?,?)",x.id(),x.name(),x.phone(),x.license());
                for(Rental x:d.rentals)insert(c,"INSERT INTO rentals VALUES (?,?,?,?,?,?,?,?,?,?)",x.id(),x.carId(),x.customerId(),x.start(),x.end(),x.rate(),x.deposit(),x.status().name(),x.actualEnd(),x.extra());
                for(Maintenance x:d.maintenance)insert(c,"INSERT INTO maintenance VALUES (?,?,?,?,?,?)",x.id(),x.carId(),x.start(),x.end(),x.description(),x.status().name());
                s.executeUpdate("INSERT INTO app_meta VALUES (1,1)");c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
}
