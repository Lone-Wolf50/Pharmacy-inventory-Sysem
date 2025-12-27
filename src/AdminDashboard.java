import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * AdminDashboard class - Admin interface for managing medicines and reports
 * Features: Add/Update/Delete medicines, Stock alerts, Reports
 */
public class AdminDashboard extends JFrame {
    private ArrayList<Medicine> medicines;
    private JTable medicineTable;
    private DefaultTableModel tableModel;
    private JButton addBtn, updateBtn, deleteBtn, refreshBtn, reportBtn, logoutBtn;

    public AdminDashboard() {
        medicines = DataManager.loadMedicines();

        setTitle("Admin Dashboard - Pharmacy Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadTableData();
        checkStockAlerts();
    }

    private void initComponents() {
        // Main panel with light purple background
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(230, 230, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel with title and logout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(230, 230, 250));

        JLabel titleLabel = new JLabel("Admin Dashboard - Medicine Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(75, 0, 130));
        topPanel.add(titleLabel, BorderLayout.WEST);

        logoutBtn = createStyledButton("LOGOUT", new Color(147, 112, 219));
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(logoutBtn, BorderLayout.EAST);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center panel with table
        String[] columns = {"ID", "Name", "Category", "Price (GHS)", "Stock", "Expiry Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        medicineTable = new JTable(tableModel);
        medicineTable.setFont(new Font("Arial", Font.PLAIN, 13));
        medicineTable.setRowHeight(25);
        medicineTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Make headers always visible with better styling - FIXED
        JTableHeader header = medicineTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setBackground(Color.BLACK);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setOpaque(true);
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value.toString());
                label.setFont(new Font("Arial", Font.BOLD, 16));
                label.setBackground(Color.BLACK);
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setHorizontalAlignment(JLabel.CENTER);
                label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                return label;
            }
        });

        medicineTable.setSelectionBackground(new Color(200, 162, 235));

        JScrollPane scrollPane = new JScrollPane(medicineTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(230, 230, 250));

        addBtn = createStyledButton("Add Medicine", new Color(147, 112, 219));
        updateBtn = createStyledButton("Update Medicine", new Color(147, 112, 219));
        deleteBtn = createStyledButton("Delete Medicine", new Color(147, 112, 219));
        refreshBtn = createStyledButton("Refresh", new Color(147, 112, 219));
        reportBtn = createStyledButton("Generate Report", new Color(147, 112, 219));

        addBtn.addActionListener(e -> addMedicine());
        updateBtn.addActionListener(e -> updateMedicine());
        deleteBtn.addActionListener(e -> deleteMedicine());
        refreshBtn.addActionListener(e -> {
            loadTableData();
            checkStockAlerts();
        });
        reportBtn.addActionListener(e -> generateReport());

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(reportBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 35));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(220, 20, 60)); // Red on hover
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        for (Medicine med : medicines) {
            tableModel.addRow(new Object[]{
                    med.getId(),
                    med.getName(),
                    med.getCategory(),
                    String.format("%.2f", med.getPrice()),
                    med.getStock(),
                    med.getExpiryDate()
            });
        }
    }

    private void checkStockAlerts() {
        StringBuilder alerts = new StringBuilder("<html><body>");
        boolean hasAlerts = false;

        alerts.append("<h3 style='color: #DC143C;'>Stock Alerts (Below 10 Units)</h3>");
        for (Medicine med : medicines) {
            if (med.getStock() < 10) {
                alerts.append("<p>• ").append(med.getName())
                        .append(" - Only ").append(med.getStock()).append(" units left!</p>");
                hasAlerts = true;
            }
        }

        if (hasAlerts) {
            alerts.append("</body></html>");
            JOptionPane.showMessageDialog(this, alerts.toString(),
                    "Stock Alert", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addMedicine() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();
        JTextField expiryField = new JTextField();

        Object[] message = {
                "Medicine ID:", idField,
                "Name:", nameField,
                "Category:", categoryField,
                "Price (GHS):", priceField,
                "Stock:", stockField,
                "Expiry Date (YYYY-MM-DD):", expiryField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add New Medicine",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String category = categoryField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int stock = Integer.parseInt(stockField.getText().trim());
                String expiry = expiryField.getText().trim();

                Medicine newMed = new Medicine(id, name, category, price, stock, expiry);
                medicines.add(newMed);
                DataManager.saveMedicines(medicines);
                loadTableData();

                JOptionPane.showMessageDialog(this, "Medicine added successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid price or stock value!",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateMedicine() {
        int selectedRow = medicineTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine to update!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Medicine med = medicines.get(selectedRow);

        JTextField nameField = new JTextField(med.getName());
        JTextField categoryField = new JTextField(med.getCategory());
        JTextField priceField = new JTextField(String.valueOf(med.getPrice()));
        JTextField stockField = new JTextField(String.valueOf(med.getStock()));
        JTextField expiryField = new JTextField(med.getExpiryDate());

        Object[] message = {
                "Name:", nameField,
                "Category:", categoryField,
                "Price (GHS):", priceField,
                "Stock:", stockField,
                "Expiry Date:", expiryField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Update Medicine",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            try {
                med.setName(nameField.getText().trim());
                med.setCategory(categoryField.getText().trim());
                med.setPrice(Double.parseDouble(priceField.getText().trim()));
                med.setStock(Integer.parseInt(stockField.getText().trim()));
                med.setExpiryDate(expiryField.getText().trim());

                DataManager.saveMedicines(medicines);
                loadTableData();

                JOptionPane.showMessageDialog(this, "Medicine updated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid price or stock value!",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteMedicine() {
        int selectedRow = medicineTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine to delete!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this medicine?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            medicines.remove(selectedRow);
            DataManager.saveMedicines(medicines);
            loadTableData();

            JOptionPane.showMessageDialog(this, "Medicine deleted successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== PHARMACY STOCK REPORT ===\n\n");
        report.append(String.format("Generated: %s\n\n", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())));

        report.append("LOW STOCK ITEMS (Below 10 units):\n");
        for (Medicine med : medicines) {
            if (med.getStock() < 10) {
                report.append(String.format("- %s (%s): %d units - GHS %.2f\n",
                        med.getName(), med.getCategory(), med.getStock(), med.getPrice()));
            }
        }

        report.append("\n\nALL MEDICINES:\n");
        for (Medicine med : medicines) {
            report.append(String.format("- %s (%s): %d units - GHS %.2f - Expires: %s\n",
                    med.getName(), med.getCategory(), med.getStock(), med.getPrice(), med.getExpiryDate()));
        }

        JTextArea textArea = new JTextArea(report.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Stock Report",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginWindow().setVisible(true);
        }
    }
}