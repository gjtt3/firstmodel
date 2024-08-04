import javax.swing.*;

public class App extends JFrame {
    public App() {
        // Set up the frame
        setTitle("Example JFrame");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Add a label
        JLabel label = new JLabel("Hello, World!", SwingConstants.CENTER);
        add(label);
    }

    public static void main(String[] args) {
        // Create and show the GUI
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new App().setVisible(true);
            }
        });
    }
}
