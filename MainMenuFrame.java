import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainMenuFrame extends JFrame {
    private JTextArea recentActivityArea;
    
    public MainMenuFrame() {
        setTitle("Desktop Billing System");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        initializeComponents();
        logActivity("User logged in");
        setVisible(true);
    }
    
    private void initializeComponents() {
        // Main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);
        
        // Create tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Create tabs
        tabbedPane.addTab("CUSTOMERS", createCustomersPanel());
        tabbedPane.addTab("PRODUCTS", createProductsPanel());
        tabbedPane.addTab("BILLING", createBillingPanel());
        
        // Recent Activity panel
        JPanel activityPanel = createRecentActivityPanel();
        
        // Add components to main panel
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(activityPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(240, 248, 255)); // Light blue background
        
        // Title
        JLabel titleLabel = new JLabel("Customers Management", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        titleLabel.setForeground(new Color(25, 25, 112));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        buttonPanel.setBackground(new Color(240, 248, 255));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        
        JButton addCustomerBtn = createStyledButton("➕ Add Customer", new Color(70, 130, 180));
        JButton showCustomersBtn = createStyledButton("👁️ Show Customers", new Color(100, 149, 237));
        
        addCustomerBtn.addActionListener(e -> {
            new AddCustomerFrame();
            logActivity("Added new customer");
        });
        
        showCustomersBtn.addActionListener(e -> {
            new ShowCustomersFrame();
            logActivity("Viewed customers list");
        });
        
        buttonPanel.add(addCustomerBtn);
        buttonPanel.add(showCustomersBtn);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(240, 255, 240)); // Light green background
        
        // Title
        JLabel titleLabel = new JLabel("Products Management", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        titleLabel.setForeground(new Color(0, 100, 0));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 15, 15));
        buttonPanel.setBackground(new Color(240, 255, 240));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        
        JButton addProductBtn = createStyledButton("➕ Add Product", new Color(34, 139, 34));
        JButton updateProductBtn = createStyledButton("✏️ Update Product", new Color(46, 139, 87));
        JButton showProductsBtn = createStyledButton("👁️ Show Products", new Color(60, 179, 113));
        
        addProductBtn.addActionListener(e -> {
            new AddProductFrame();
            logActivity("Added new product");
        });
        
        updateProductBtn.addActionListener(e -> {
            new UpdateProductFrame();
            logActivity("Updated product details");
        });
        
        showProductsBtn.addActionListener(e -> {
            new ShowProductsFrame();
            logActivity("Viewed products list");
        });
        
        buttonPanel.add(addProductBtn);
        buttonPanel.add(updateProductBtn);
        buttonPanel.add(showProductsBtn);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBillingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(255, 245, 238)); // Light orange background
        
        // Title
        JLabel titleLabel = new JLabel("Billing Operations", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        titleLabel.setForeground(new Color(165, 42, 42));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        buttonPanel.setBackground(new Color(255, 245, 238));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        
        JButton generateBillBtn = createStyledButton("🧾 Generate Bill", new Color(205, 92, 92));
        JButton logoutBtn = createStyledButton("🚪 Logout", new Color(178, 34, 34));
        
        generateBillBtn.addActionListener(e -> {
            new GenerateBillFrame();
            logActivity("Generated new bill");
        });
        
        logoutBtn.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", "Logout", 
                JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                logActivity("User logged out");
                new LoginFrame();
                dispose();
            }
        });
        
        buttonPanel.add(generateBillBtn);
        buttonPanel.add(logoutBtn);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createRecentActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Recent Activity"),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(0, 100)); // Fixed height
        
        recentActivityArea = new JTextArea();
        recentActivityArea.setEditable(false);
        recentActivityArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        recentActivityArea.setBackground(new Color(248, 248, 248));
        recentActivityArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JScrollPane scrollPane = new JScrollPane(recentActivityArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(backgroundColor.darker(), 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(backgroundColor.brighter());
            }
            
            public void mouseExited(MouseEvent e) {
                button.setBackground(backgroundColor);
            }
        });
        
        return button;
    }
    
    private void logActivity(String activity) {
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        String logEntry = "[" + timestamp + "] " + activity + "\n";
        
        // Add to recent activity area
        recentActivityArea.append(logEntry);
        
        // Auto-scroll to bottom
        recentActivityArea.setCaretPosition(recentActivityArea.getDocument().getLength());
        
        // Keep only last 10 activities
        String[] lines = recentActivityArea.getText().split("\n");
        if (lines.length > 10) {
            StringBuilder sb = new StringBuilder();
            for (int i = lines.length - 10; i < lines.length; i++) {
                sb.append(lines[i]).append("\n");
            }
            recentActivityArea.setText(sb.toString());
        }
    }
}