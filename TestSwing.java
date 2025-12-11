import javax.swing.*;

public class TestSwing {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test - JavaTravel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);
            frame.setLocationRelativeTo(null);
            
            JLabel label = new JLabel("Si ves este mensaje, Swing funciona correctamente!");
            frame.add(label);
            
            frame.setVisible(true);
            System.out.println("Ventana abierta");
        });
    }
}
