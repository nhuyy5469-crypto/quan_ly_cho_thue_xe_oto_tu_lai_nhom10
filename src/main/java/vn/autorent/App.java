package vn.autorent;

import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.util.Arrays;

public final class App {
    public static void main(String[] args) {
        if(GraphicsEnvironment.isHeadless()){System.err.println("Cần môi trường desktop để mở giao diện Swing.");return;}
        SwingUtilities.invokeLater(()->{
            try{
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                UIManager.put("OptionPane.messageFont",new Font("Dialog",Font.PLAIN,14));
                UIManager.put("Label.font",new Font("Dialog",Font.PLAIN,14));
                Repository repository;
                String url=System.getenv("AUTORENT_DB_URL");
                if(url!=null&&!url.isBlank())repository=new JdbcRepository(url,System.getenv().getOrDefault("AUTORENT_DB_USER","root"),System.getenv().getOrDefault("AUTORENT_DB_PASSWORD",""));
                else repository=new FileRepository(Path.of(System.getProperty("autorent.data","data/autorent.tsv")));
                RentalService service=new RentalService(repository);
                String role=login();
                if(role==null)return;
                JFrame window=new JFrame("AutoRent • Quản lý cho thuê ô tô tự lái");
                window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
                window.setContentPane(new MainView(service,role));
                window.setSize(1250,780);window.setMinimumSize(new Dimension(1024,650));window.setLocationRelativeTo(null);window.setVisible(true);
            }catch(Exception e){e.printStackTrace();JOptionPane.showMessageDialog(null,"Không mở được chương trình: "+e.getMessage(),"Lỗi",JOptionPane.ERROR_MESSAGE);}
        });
    }
    static String login(){
        JTextField user=new JTextField("admin",18);JPasswordField pass=new JPasswordField(18);
        JPanel p=new JPanel(new GridLayout(0,1,3,6));p.add(new JLabel("AutoRent — Đăng nhập"));p.add(new JLabel("Tài khoản"));p.add(user);p.add(new JLabel("Mật khẩu"));p.add(pass);p.add(new JLabel("Demo: admin / admin123 hoặc staff / staff123"));
        while(JOptionPane.showConfirmDialog(null,p,"AutoRent",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            String u=user.getText().trim();char[] a=pass.getPassword();boolean valid=(u.equals("admin")&&Arrays.equals(a,"admin123".toCharArray()))||(u.equals("staff")&&Arrays.equals(a,"staff123".toCharArray()));Arrays.fill(a,'\0');
            if(valid)return u;pass.setText("");JOptionPane.showMessageDialog(null,"Sai tài khoản hoặc mật khẩu.");
        }
        return null;
    }
}
