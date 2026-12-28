package vn.autorent;

import vn.autorent.ui.MainFrame;

import javax.swing.SwingUtilities;

/**
 * Điểm khởi chạy chính của chương trình AutoRent.
 * Dùng giao diện Swing mặc định (không tự đổi LookAndFeel hay màu nút).
 */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
