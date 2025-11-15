import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ShowProductsFrame extends JFrame {
    public ShowProductsFrame() {
        setTitle("All Products");
        setSize(400, 300);
        setLocationRelativeTo(null);
        
        initializeComponents();
        setVisible(true);
    }
    
    private void initializeComponents() {
        // Load products from database
        ArrayList<Product> products = SQLiteDatabase.loadProducts();
        
        // Create table data
        String[] columnNames = {"Name", "Price", "Quantity"};
        Object[][] data = new Object[products.size()][3];
        
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            data[i][0] = p.getName();
            data[i][1] = "₹" + p.getPrice();
            data[i][2] = p.getQuantity();
        }
        
        JTable table = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(table);
        
        add(scrollPane, BorderLayout.CENTER);
        
        // Close button
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}