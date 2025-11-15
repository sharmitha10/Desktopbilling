import javax.swing.*;
import java.awt.*;

public class AddCustomerFrame extends JFrame {
    private JTextField nameField, phoneField;
    private JButton saveBtn, cancelBtn;

    public AddCustomerFrame() {
        setTitle("Add Customer");
        setSize(500, 300); // Larger size
        setLocationRelativeTo(null);

        initializeComponents();
        setVisible(true);
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Larger font for labels
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(nameLabel);

        nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.PLAIN, 16));
        mainPanel.add(nameField);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(phoneLabel);

        phoneField = new JTextField();
        phoneField.setFont(new Font("Arial", Font.PLAIN, 16));
        mainPanel.add(phoneField);

        saveBtn = new JButton("Save");
        saveBtn.setFont(new Font("Arial", Font.BOLD, 16));
        cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 16));

        saveBtn.addActionListener(e -> saveCustomer());
        cancelBtn.addActionListener(e -> dispose());

        mainPanel.add(saveBtn);
        mainPanel.add(cancelBtn);

        add(mainPanel);
    }

    private void saveCustomer() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        if (!Customer.isValidPhoneNumber(phone)) {
            JOptionPane.showMessageDialog(this, "Invalid phone number! Must be 10 digits.");
            return;
        }

        Customer customer = new Customer(name, phone);
        SQLiteDatabase.saveCustomer(customer);

        JOptionPane.showMessageDialog(this, "Customer added successfully!");
        dispose();
    }
}