import java.io.*;
import java.util.ArrayList;

/**
 * DataManager class - Handles file-based data persistence
 * Saves and loads medicines, prescriptions, and transactions from files
 */
public class DataManager {
    private static final String MEDICINE_FILE = "medicines.dat";
    private static final String PRESCRIPTION_FILE = "prescriptions.dat";
    private static final String TRANSACTION_FILE = "transactions.dat";
    private static final String CUSTOMER_FILE = "customers.dat";

    // Save medicines to file
    public static void saveMedicines(ArrayList<Medicine> medicines) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(MEDICINE_FILE))) {
            oos.writeObject(medicines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load medicines from file
    @SuppressWarnings("unchecked")
    public static ArrayList<Medicine> loadMedicines() {
        ArrayList<Medicine> medicines = new ArrayList<>();
        File file = new File(MEDICINE_FILE);

        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                medicines = (ArrayList<Medicine>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        } else {
            // Initialize with sample data if file doesn't exist
            medicines.add(new Medicine("M001", "Paracetamol", "Painkiller", 5.50, 150, "2026-12-31"));
            medicines.add(new Medicine("M002", "Ibuprofen", "Anti-inflammatory", 8.00, 100, "2025-11-30"));
            medicines.add(new Medicine("M003", "Amoxicillin", "Antibiotic", 12.50, 75, "2025-06-15"));
            medicines.add(new Medicine("M004", "Cough Syrup", "Cold & Flu", 7.00, 50, "2025-09-20"));
            medicines.add(new Medicine("M005", "Vitamin C", "Supplement", 10.00, 8, "2026-03-10"));
            saveMedicines(medicines);
        }

        return medicines;
    }

    // Save prescriptions to file
    public static void savePrescriptions(ArrayList<Prescription> prescriptions) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PRESCRIPTION_FILE))) {
            oos.writeObject(prescriptions);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load prescriptions from file
    @SuppressWarnings("unchecked")
    public static ArrayList<Prescription> loadPrescriptions() {
        ArrayList<Prescription> prescriptions = new ArrayList<>();
        File file = new File(PRESCRIPTION_FILE);

        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                prescriptions = (ArrayList<Prescription>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }

        return prescriptions;
    }

    // Save transactions to file
    public static void saveTransactions(ArrayList<Transaction> transactions) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(TRANSACTION_FILE))) {
            oos.writeObject(transactions);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load transactions from file
    @SuppressWarnings("unchecked")
    public static ArrayList<Transaction> loadTransactions() {
        ArrayList<Transaction> transactions = new ArrayList<>();
        File file = new File(TRANSACTION_FILE);

        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                transactions = (ArrayList<Transaction>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }

        return transactions;
    }

    // Save customers to file
    public static void saveCustomers(ArrayList<Customer> customers) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(CUSTOMER_FILE))) {
            oos.writeObject(customers);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load customers from file
    @SuppressWarnings("unchecked")
    public static ArrayList<Customer> loadCustomers() {
        ArrayList<Customer> customers = new ArrayList<>();
        File file = new File(CUSTOMER_FILE);

        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                customers = (ArrayList<Customer>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }

        return customers;
    }
}