import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AddProductFrame extends JFrame {
    private JTextField nameField, priceField, quantityField;
    private JButton saveBtn, cancelBtn;
    
    public AddProductFrame() {
        setTitle("Add Product");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initializeComponents();
        setVisible(true);
    }
    
    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(new JLabel("Product Name:"));
        nameField = new JTextField();
        mainPanel.add(nameField);
        
        mainPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        mainPanel.add(priceField);
        
        mainPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        mainPanel.add(quantityField);
        
        saveBtn = new JButton("Save");
        cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> saveProduct());
        cancelBtn.addActionListener(e -> dispose());
        
        mainPanel.add(saveBtn);
        mainPanel.add(cancelBtn);
        
        add(mainPanel);
    }
    
    private void saveProduct() {
        try {
            String name = nameField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter product name!");
                return;
            }
            
            // Save to database using your existing logic
            Product product = new Product(name, price, quantity);
            SQLiteDatabase.saveProduct(product);
            
            JOptionPane.showMessageDialog(this, "Product added successfully!");
            dispose();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for price and quantity!");
        }
    }
}