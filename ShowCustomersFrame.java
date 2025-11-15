import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ShowCustomersFrame extends JFrame {
    public ShowCustomersFrame() {
        setTitle("All Customers");
        setSize(800, 600); // Larger size
        setLocationRelativeTo(null);
        
        initializeComponents();
        setVisible(true);
    }
    
    private void initializeComponents() {
        ArrayList<Customer> customers = SQLiteDatabase.loadCustomers();
        
        String[] columnNames = {"Name", "Phone Number"};
        Object[][] data = new Object[customers.size()][2];
        
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            data[i][0] = c.getName();
            data[i][1] = c.getPhoneNumber();
        }
        
        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        JButton closeBtn = new JButton("Close");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        closeBtn.addActionListener(e -> dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeBtn);
        
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}