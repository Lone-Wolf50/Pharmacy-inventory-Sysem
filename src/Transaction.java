import java.io.Serializable;

/**
 * Transaction class - Represents a purchase transaction
 * Records customer purchases for transaction history
 */
public class Transaction implements Serializable {
    private String transactionId;
    private String customerName;
    private String medicineName;
    private int quantity;
    private double totalAmount;
    private String date;

    public Transaction(String transactionId, String customerName, String medicineName,
                       int quantity, double totalAmount, String date) {
        this.transactionId = transactionId;
        this.customerName = customerName;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.date = date;
    }

    // Getters and Setters
    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId='" + transactionId + '\'' +
                ", customerName='" + customerName + '\'' +
                ", medicineName='" + medicineName + '\'' +
                ", quantity=" + quantity +
                ", totalAmount=" + totalAmount +
                ", date='" + date + '\'' +
                '}';
    }
}