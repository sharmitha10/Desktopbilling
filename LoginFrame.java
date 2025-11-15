import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, signupButton, exitButton;
    
    public LoginFrame() {
        setTitle("Desktop Billing System");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window
        setResizable(false);
        
        // Initialize components
        initializeComponents();
        
        setVisible(true);
    }
    
    private void initializeComponents() {
        // Main panel with padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("DESKTOP BILLING SYSTEM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Username field
        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        usernamePanel.add(new JLabel("Username:"));
        usernameField = new JTextField(15);
        usernamePanel.add(usernameField);
        
        // Password field
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passwordPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField(15);
        passwordPanel.add(passwordField);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        loginButton = new JButton("Login");
        signupButton = new JButton("Signup");
        exitButton = new JButton("Exit");
        
        buttonPanel.add(loginButton);
        buttonPanel.add(signupButton);
        buttonPanel.add(exitButton);
        
        // Add action listeners
        loginButton.addActionListener(new LoginListener());
        signupButton.addActionListener(new SignupListener());
        exitButton.addActionListener(new ExitListener());
        
        // Add all components to main panel
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Space
        mainPanel.add(usernamePanel);
        mainPanel.add(passwordPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Space
        mainPanel.add(buttonPanel);
        
        add(mainPanel);
    }
    
    // Login button action - FIXED VERSION
    private class LoginListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(LoginFrame.this, 
                    "Please enter both username and password!");
                return;
            }
            
            // Use your existing login logic
            if (User.login(username, password)) {
                JOptionPane.showMessageDialog(LoginFrame.this, "Login successful!");
                
                // FIX: Open main menu and close login
                new MainMenuFrame().setVisible(true);
                dispose(); // Close login window
                
            } else {
                JOptionPane.showMessageDialog(LoginFrame.this, "Invalid credentials!");
            }
        }
    }
    
    // Signup button action
    private class SignupListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(LoginFrame.this, 
                    "Please enter both username and password!");
                return;
            }
            
            // Use your existing signup logic
            if (User.signup(username, password)) {
                JOptionPane.showMessageDialog(LoginFrame.this, 
                    "Signup successful! Please login.");
                // Clear fields
                usernameField.setText("");
                passwordField.setText("");
            } else {
                JOptionPane.showMessageDialog(LoginFrame.this, "Username already exists!");
            }
        }
    }
    
    // Exit button action
    private class ExitListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            int result = JOptionPane.showConfirmDialog(LoginFrame.this,
                "Are you sure you want to exit?", "Exit",
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        }
    }
}