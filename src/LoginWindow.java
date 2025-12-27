import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * LoginWindow class - Handles user authentication and customer registration
 * Default credentials:
 * Admin: admin/admin123
 * Staff: staff/staff123
 * Customers: Must register first
 */
public class LoginWindow extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JButton loginButton, registerButton;
    private ArrayList<Customer> customers;
    private static ArrayList<Customer> sessionCustomers = new ArrayList<>(); // In-memory only

    public LoginWindow() {
        // Load existing customers from file
        customers = DataManager.loadCustomers();

        // Add session customers (registered in current session only)
        customers.addAll(sessionCustomers);

        setTitle("Pharmacy Management System - Login");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Add window listener to clear session data on close
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // Clear session-only customers when closing entire application
                sessionCustomers.clear();
                System.exit(0);
            }
        });

        initComponents();
    }

    private void initComponents() {
        // Main panel with light purple background
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(230, 230, 250)); // Lavender

        // Title Label
        JLabel titleLabel = new JLabel("Pharmacy Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(75, 0, 130)); // Indigo
        titleLabel.setBounds(50, 30, 400, 30);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Please Login to Continue");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setBounds(50, 65, 400, 20);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(subtitleLabel);

        // Username Label and Field
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setBounds(80, 110, 100, 25);
        mainPanel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setBounds(80, 140, 290, 35);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        mainPanel.add(usernameField);

        // Password Label and Field
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passLabel.setBounds(80, 190, 100, 25);
        mainPanel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBounds(80, 220, 290, 35);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        mainPanel.add(passwordField);

        // Role Label and ComboBox
        JLabel roleLabel = new JLabel("Login As:");
        roleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        roleLabel.setBounds(80, 270, 100, 25);
        mainPanel.add(roleLabel);

        roleComboBox = new JComboBox<>(new String[]{"Admin", "Staff", "Customer"});
        roleComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        roleComboBox.setBounds(80, 300, 290, 35);
        roleComboBox.setBackground(Color.WHITE);
        mainPanel.add(roleComboBox);

        // Login Button with sea blue color
        loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setBounds(80, 360, 290, 45);
        loginButton.setBackground(new Color(32, 178, 170)); // Light Sea Green
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect for login button
        loginButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(new Color(0, 139, 139)); // Darker cyan
            }

            @Override
            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(new Color(32, 178, 170));
            }
        });

        loginButton.addActionListener(e -> handleLogin());
        mainPanel.add(loginButton);

        // Register Button
        registerButton = new JButton("REGISTER AS CUSTOMER");
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setBounds(80, 425, 290, 40);
        registerButton.setBackground(new Color(147, 112, 219)); // Medium purple
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect for register button
        registerButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                registerButton.setBackground(new Color(138, 43, 226)); // Blue violet
            }

            @Override
            public void mouseExited(MouseEvent e) {
                registerButton.setBackground(new Color(147, 112, 219));
            }
        });

        registerButton.addActionListener(e -> showRegistrationDialog());
        mainPanel.add(registerButton);

        add(mainPanel);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter username and password",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Simple authentication
        boolean authenticated = false;

        if (role.equals("Admin") && username.equals("admin") && password.equals("admin123")) {
            authenticated = true;
            new AdminDashboard().setVisible(true);
        } else if (role.equals("Staff") && username.equals("staff") && password.equals("staff123")) {
            authenticated = true;
            new StaffDashboard().setVisible(true);
        } else if (role.equals("Customer")) {
            // Verify customer credentials
            Customer customer = findCustomer(username, password);
            if (customer != null) {
                authenticated = true;
                new CustomerDashboard(customer).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid customer credentials!\n\nPlease register first or check your username/password.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (authenticated) {
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid credentials. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private Customer findCustomer(String username, String password) {
        for (Customer customer : customers) {
            if (customer.getUsername().equals(username) && customer.getPassword().equals(password)) {
                return customer;
            }
        }
        return null;
    }

    private void showRegistrationDialog() {
        JDialog registrationDialog = new JDialog(this, "Customer Registration", true);
        registrationDialog.setSize(400, 400);
        registrationDialog.setLocationRelativeTo(this);
        registrationDialog.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(230, 230, 250));

        // Title
        JLabel titleLabel = new JLabel("Register New Customer Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(75, 0, 130));
        titleLabel.setBounds(50, 20, 300, 30);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel);

        // Username
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 13));
        userLabel.setBounds(50, 70, 100, 25);
        panel.add(userLabel);

        JTextField regUsernameField = new JTextField();
        regUsernameField.setFont(new Font("Arial", Font.PLAIN, 13));
        regUsernameField.setBounds(50, 100, 300, 30);
        regUsernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        panel.add(regUsernameField);

        // Password
        JLabel passLabel = new JLabel("Password (min 8 characters):");
        passLabel.setFont(new Font("Arial", Font.BOLD, 13));
        passLabel.setBounds(50, 145, 250, 25);
        panel.add(passLabel);

        JPasswordField regPasswordField = new JPasswordField();
        regPasswordField.setFont(new Font("Arial", Font.PLAIN, 13));
        regPasswordField.setBounds(50, 175, 300, 30);
        regPasswordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        panel.add(regPasswordField);

        // Confirm Password
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Arial", Font.BOLD, 13));
        confirmLabel.setBounds(50, 220, 200, 25);
        panel.add(confirmLabel);

        JPasswordField confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Arial", Font.PLAIN, 13));
        confirmPasswordField.setBounds(50, 250, 300, 30);
        confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        panel.add(confirmPasswordField);

        // Register Button
        JButton regButton = new JButton("REGISTER");
        regButton.setFont(new Font("Arial", Font.BOLD, 14));
        regButton.setBounds(50, 300, 140, 40);
        regButton.setBackground(new Color(32, 178, 170));
        regButton.setForeground(Color.WHITE);
        regButton.setFocusPainted(false);
        regButton.setBorderPainted(false);
        regButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        regButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                regButton.setBackground(new Color(0, 139, 139));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                regButton.setBackground(new Color(32, 178, 170));
            }
        });

        regButton.addActionListener(e -> {
            String username = regUsernameField.getText().trim();
            String password = new String(regPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            // Validation
            if (username.isEmpty() &&  password.isEmpty() && confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(registrationDialog,
                        "All fields are required!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (password.length() < 8) {
                JOptionPane.showMessageDialog(registrationDialog,
                        "Password must be at least 8 characters long!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(registrationDialog,
                        "Passwords do not match!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if username already exists
            for (Customer customer : customers) {
                if (customer.getUsername().equals(username)) {
                    JOptionPane.showMessageDialog(registrationDialog,
                            "Username already exists! Please choose another.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // Register new customer (session-only, not saved to file)
            Customer newCustomer = new Customer(username, password);
            sessionCustomers.add(newCustomer);
            customers.add(newCustomer);
            // DO NOT save to file - only keep in memory for this session

            JOptionPane.showMessageDialog(registrationDialog,
                    "Registration Successful!\n\nYou can now login with your credentials.\n(Valid for this session only)",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            registrationDialog.dispose();
        });

        panel.add(regButton);

        // Cancel Button
        JButton cancelButton = new JButton("CANCEL");
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        cancelButton.setBounds(210, 300, 140, 40);
        cancelButton.setBackground(new Color(147, 112, 219));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setBorderPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        cancelButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                cancelButton.setBackground(new Color(220, 20, 60));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                cancelButton.setBackground(new Color(147, 112, 219));
            }
        });

        cancelButton.addActionListener(e -> registrationDialog.dispose());
        panel.add(cancelButton);

        registrationDialog.add(panel);
        registrationDialog.setVisible(true);
    }
}