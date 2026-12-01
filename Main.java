import javax.swing.*;
public class Main {

    public static void main(String[] args) {
        
        
        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Java Clock");

            frame.setSize(1200, 1200);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            ClockPanel clockPanel = new ClockPanel();
            frame.add(clockPanel);

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}