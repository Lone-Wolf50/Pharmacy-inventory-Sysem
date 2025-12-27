import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * StaffDashboard class - Staff interface for managing prescriptions
 * Features: Record prescriptions, Search medicines, View prescriptions, Stock alerts
 */
public class StaffDashboard extends JFrame {
    private ArrayList<Medicine> medicines;
    private ArrayList<Prescription> prescriptions;
    private JTable prescriptionTable;
    private DefaultTableModel tableModel;
    private JButton recordBtn, searchBtn, viewMedBtn, stockAlertBtn, logoutBtn;

    public StaffDashboard() {
        medicines = DataManager.loadMedicines();
        prescriptions = DataManager.loadPrescriptions();

        setTitle("Staff Dashboard - Pharmacy Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadTableData();
    }

    private void initComponents() {
        // Main panel with light purple background
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(230, 230, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(230, 230, 250));

        JLabel titleLabel = new JLabel("Staff Dashboard - Prescription Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(75, 0, 130));
        topPanel.add(titleLabel, BorderLayout.WEST);

        logoutBtn = createStyledButton("LOGOUT", new Color(147, 112, 219));
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(logoutBtn, BorderLayout.EAST);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center panel with table
        String[] columns = {"Prescription ID", "Customer", "Medicine", "Quantity", "Date", "Doctor"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        prescriptionTable = new JTable(tableModel);
        prescriptionTable.setFont(new Font("Arial", Font.PLAIN, 13));
        prescriptionTable.setRowHeight(25);
        prescriptionTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Make headers always visible with better styling - FIXED
        JTableHeader header = prescriptionTable.getTableHeader();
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

        prescriptionTable.setSelectionBackground(new Color(200, 162, 235));

        JScrollPane scrollPane = new JScrollPane(prescriptionTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 200)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(230, 230, 250));

        recordBtn = createStyledButton("Record Prescription", new Color(147, 112, 219));
        searchBtn = createStyledButton("Search Medicine", new Color(147, 112, 219));
        viewMedBtn = createStyledButton("View Medicines", new Color(147, 112, 219));
        stockAlertBtn = createStyledButton("Stock Alerts", new Color(147, 112, 219));
        JButton deleteBtn = createStyledButton("Delete Prescription", new Color(147, 112, 219));

        recordBtn.addActionListener(e -> recordPrescription());
        searchBtn.addActionListener(e -> searchMedicine());
        viewMedBtn.addActionListener(e -> viewMedicines());
        stockAlertBtn.addActionListener(e -> showStockAlerts());
        deleteBtn.addActionListener(e -> deletePrescription());

        buttonPanel.add(recordBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(viewMedBtn);
        buttonPanel.add(stockAlertBtn);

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
        button.setPreferredSize(new Dimension(160, 35));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(220, 20, 60));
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
        for (Prescription p : prescriptions) {
            tableModel.addRow(new Object[]{
                    p.getPrescriptionId(),
                    p.getCustomerName(),
                    p.getMedicineName(),
                    p.getQuantity(),
                    p.getDate(),
                    p.getDoctorName()
            });
        }
    }

    private void recordPrescription() {
        JTextField prescIdField = new JTextField("P" + System.currentTimeMillis());
        JTextField customerField = new JTextField();
        JTextField medicineField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField doctorField = new JTextField();

        Object[] message = {
                "Prescription ID:", prescIdField,
                "Customer Name:", customerField,
                "Medicine Name:", medicineField,
                "Quantity:", quantityField,
                "Doctor Name:", doctorField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Record Prescription",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            try {
                String prescId = prescIdField.getText().trim();
                String customer = customerField.getText().trim();
                String medicine = medicineField.getText().trim();
                int quantity = Integer.parseInt(quantityField.getText().trim());
                String doctor = doctorField.getText().trim();
                String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

                Prescription newPresc = new Prescription(prescId, customer, medicine,
                        quantity, date, doctor);
                prescriptions.add(newPresc);
                DataManager.savePrescriptions(prescriptions);
                loadTableData();

                JOptionPane.showMessageDialog(this, "Prescription recorded successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid quantity value!",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchMedicine() {
        String searchTerm = JOptionPane.showInputDialog(this,
                "Enter medicine name or category:",
                "Search Medicine",
                JOptionPane.QUESTION_MESSAGE);

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            StringBuilder results = new StringBuilder("<html><body><h3>Search Results:</h3>");
            boolean found = false;

            for (Medicine med : medicines) {
                if (med.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        med.getCategory().toLowerCase().contains(searchTerm.toLowerCase())) {
                    results.append(String.format("<p><b>%s</b> (%s)<br/>Price: GHS %.2f | Stock: %d | Expires: %s</p>",
                            med.getName(), med.getCategory(), med.getPrice(), med.getStock(), med.getExpiryDate()));
                    found = true;
                }
            }

            if (!found) {
                results.append("<p>No medicines found matching your search.</p>");
            }

            results.append("</body></html>");

            JLabel label = new JLabel(results.toString());
            JScrollPane scrollPane = new JScrollPane(label);
            scrollPane.setPreferredSize(new Dimension(500, 300));

            JOptionPane.showMessageDialog(this, scrollPane, "Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewMedicines() {
        String[] columns = {"ID", "Name", "Category", "Price (GHS)", "Stock", "Expiry Date"};
        DefaultTableModel medTableModel = new DefaultTableModel(columns, 0);

        for (Medicine med : medicines) {
            medTableModel.addRow(new Object[]{
                    med.getId(),
                    med.getName(),
                    med.getCategory(),
                    String.format("%.2f", med.getPrice()),
                    med.getStock(),
                    med.getExpiryDate()
            });
        }

        JTable medTable = new JTable(medTableModel);
        medTable.setFont(new Font("Arial", Font.PLAIN, 12));
        medTable.setRowHeight(25);
        medTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        medTable.getTableHeader().setBackground(new Color(147, 112, 219));
        medTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(medTable);
        scrollPane.setPreferredSize(new Dimension(750, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Available Medicines",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showStockAlerts() {
        StringBuilder alerts = new StringBuilder("<html><body>");
        boolean hasAlerts = false;

        alerts.append("<h3 style='color: #DC143C;'>Stock Alerts (Below 10 Units)</h3>");
        for (Medicine med : medicines) {
            if (med.getStock() < 10) {
                alerts.append(String.format("<p>• <b>%s</b> - Only %d units left!</p>",
                        med.getName(), med.getStock()));
                hasAlerts = true;
            }
        }

        if (!hasAlerts) {
            alerts.append("<p>No stock alerts. All medicines have sufficient stock.</p>");
        }

        alerts.append("</body></html>");

        JOptionPane.showMessageDialog(this, alerts.toString(),
                "Stock Alert", hasAlerts ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    private void deletePrescription() {
        int selectedRow = prescriptionTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a prescription to delete!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Prescription selectedPrescription = prescriptions.get(selectedRow);

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Are you sure you want to delete this prescription?\n\nID: %s\nCustomer: %s\nMedicine: %s",
                        selectedPrescription.getPrescriptionId(),
                        selectedPrescription.getCustomerName(),
                        selectedPrescription.getMedicineName()),
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            prescriptions.remove(selectedRow);
            DataManager.savePrescriptions(prescriptions);
            loadTableData();

            JOptionPane.showMessageDialog(this,
                    "Prescription deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        }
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