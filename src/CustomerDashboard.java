import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * CustomerDashboard class - Customer interface for buying medicines
 * Features: Deposit money, Buy medicines, Search, Transaction history
 */
public class CustomerDashboard extends JFrame {
    private Customer customer;
    private ArrayList<Medicine> medicines;
    private ArrayList<Transaction> transactions;
    private ArrayList<Customer> customers;

    private JLabel balanceLabel;
    private JTable medicineTable;
    private DefaultTableModel tableModel;
    private JButton depositBtn, buyBtn, searchBtn, historyBtn, logoutBtn;

    public CustomerDashboard(Customer customer) {
        this.customer = customer;

        medicines = DataManager.loadMedicines();
        transactions = DataManager.loadTransactions();
        customers = DataManager.loadCustomers();

        setTitle("Customer Dashboard - Pharmacy Management System");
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

        JPanel leftTop = new JPanel(new GridLayout(2, 1));
        leftTop.setBackground(new Color(230, 230, 250));

        JLabel titleLabel = new JLabel("Customer Dashboard - Welcome " + customer.getUsername());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(75, 0, 130));
        leftTop.add(titleLabel);

        balanceLabel = new JLabel("Account Balance: GHS " + String.format("%.2f", customer.getAccountBalance()));
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        balanceLabel.setForeground(new Color(0, 128, 0));
        leftTop.add(balanceLabel);

        topPanel.add(leftTop, BorderLayout.WEST);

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

        depositBtn = createStyledButton("Deposit Money", new Color(147, 112, 219));
        buyBtn = createStyledButton("Buy Medicine", new Color(147, 112, 219));
        searchBtn = createStyledButton("Search Medicine", new Color(147, 112, 219));
        historyBtn = createStyledButton("Transaction History", new Color(147, 112, 219));

        depositBtn.addActionListener(e -> depositMoney());
        buyBtn.addActionListener(e -> buyMedicine());
        searchBtn.addActionListener(e -> searchMedicine());
        historyBtn.addActionListener(e -> showTransactionHistory());

        buttonPanel.add(depositBtn);
        buttonPanel.add(buyBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(historyBtn);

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
        button.setPreferredSize(new Dimension(170, 35));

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

    private void updateBalanceLabel() {
        balanceLabel.setText("Account Balance: GHS " + String.format("%.2f", customer.getAccountBalance()));
    }

    private void saveCustomerData() {
        // Update customer in the list but DO NOT save to file
        // Only keep in memory for current session
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getUsername().equals(customer.getUsername())) {
                customers.set(i, customer);
                break;
            }
        }
        // Intentionally NOT calling DataManager.saveCustomers() here
    }

    private void depositMoney() {
        String amountStr = JOptionPane.showInputDialog(this,
                "Enter amount to deposit (GHS):",
                "Deposit Money",
                JOptionPane.QUESTION_MESSAGE);

        if (amountStr != null && !amountStr.trim().isEmpty()) {
            try {
                double amount = Double.parseDouble(amountStr.trim());
                if (amount > 0) {
                    customer.setAccountBalance(customer.getAccountBalance() + amount);
                    saveCustomerData();
                    updateBalanceLabel();

                    JOptionPane.showMessageDialog(this,
                            String.format("Successfully deposited GHS %.2f\nNew Balance: GHS %.2f",
                                    amount, customer.getAccountBalance()),
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Amount must be greater than zero!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Invalid amount!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void buyMedicine() {
        int selectedRow = medicineTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a medicine to buy!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Medicine selectedMed = medicines.get(selectedRow);

        if (selectedMed.getStock() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "This medicine is out of stock!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String quantityStr = JOptionPane.showInputDialog(this,
                String.format("Enter quantity to buy (Available: %d, Price: GHS %.2f each):",
                        selectedMed.getStock(), selectedMed.getPrice()),
                "Buy Medicine",
                JOptionPane.QUESTION_MESSAGE);

        if (quantityStr != null && !quantityStr.trim().isEmpty()) {
            try {
                int quantity = Integer.parseInt(quantityStr.trim());

                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Quantity must be greater than zero!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (quantity > selectedMed.getStock()) {
                    JOptionPane.showMessageDialog(this,
                            "Not enough stock available!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double totalCost = quantity * selectedMed.getPrice();

                if (customer.getAccountBalance() < totalCost) {
                    JOptionPane.showMessageDialog(this,
                            String.format("Insufficient balance!\nTotal Cost: GHS %.2f\nYour Balance: GHS %.2f",
                                    totalCost, customer.getAccountBalance()),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Process purchase
                selectedMed.setStock(selectedMed.getStock() - quantity);
                customer.setAccountBalance(customer.getAccountBalance() - totalCost);

                // Record transaction
                String transId = "T" + System.currentTimeMillis();
                String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                Transaction trans = new Transaction(transId, customer.getUsername(),
                        selectedMed.getName(), quantity, totalCost, date);
                transactions.add(trans);

                // Save data
                DataManager.saveMedicines(medicines);
                DataManager.saveTransactions(transactions);
                saveCustomerData();

                loadTableData();
                updateBalanceLabel();

                JOptionPane.showMessageDialog(this,
                        String.format("Purchase Successful!\n\nMedicine: %s\nQuantity: %d\nTotal: GHS %.2f\nRemaining Balance: GHS %.2f",
                                selectedMed.getName(), quantity, totalCost, customer.getAccountBalance()),
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Invalid quantity!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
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
                    results.append(String.format("<p><b>%s</b> (%s)<br/>Price: GHS %.2f | Stock: %d units | Expires: %s</p>",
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

    private void showTransactionHistory() {
        StringBuilder history = new StringBuilder("<html><body>");
        history.append("<h3>Transaction History for ").append(customer.getUsername()).append("</h3>");

        boolean hasTransactions = false;
        for (Transaction trans : transactions) {
            if (trans.getCustomerName().equals(customer.getUsername())) {
                history.append(String.format("<p><b>%s</b><br/>Medicine: %s<br/>Quantity: %d<br/>Amount: GHS %.2f<br/>Date: %s</p><hr/>",
                        trans.getTransactionId(), trans.getMedicineName(),
                        trans.getQuantity(), trans.getTotalAmount(), trans.getDate()));
                hasTransactions = true;
            }
        }

        if (!hasTransactions) {
            history.append("<p>No transactions found.</p>");
        }

        history.append("</body></html>");

        JLabel label = new JLabel(history.toString());
        JScrollPane scrollPane = new JScrollPane(label);
        scrollPane.setPreferredSize(new Dimension(550, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Transaction History",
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