import javax.swing.*;
import java.awt.*;

public class LoginPanelExample {
    public static void main(String[] args) {
        // Create the main frame
        JFrame frame = new JFrame("Login Panel");
        frame.setSize(400, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Create a panel
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Add components
        JLabel userLabel = new JLabel("Username:");
        JTextField userText = new JTextField();

        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordText = new JPasswordField();

        JButton loginButton = new JButton("Login");

        // Add components to panel
        panel.add(userLabel);
        panel.add(userText);
        panel.add(passwordLabel);
        panel.add(passwordText);
        panel.add(new JLabel()); // empty cell
        panel.add(loginButton);

        // Add panel to frame
        frame.add(panel, BorderLayout.CENTER);

        // Add action listener
        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passwordText.getPassword());
            JOptionPane.showMessageDialog(frame, "Username: " + username + "\nPassword: " + password);
        });

        // Display the frame
        frame.setVisible(true);
    }
}
