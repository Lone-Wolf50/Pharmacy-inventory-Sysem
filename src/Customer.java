import java.io.Serializable;

/**
 * Customer class - Represents a registered customer account
 * Stores customer credentials and account balance
 */
public class Customer implements Serializable {
    private String username;
    private String password;
    private double accountBalance;

    public Customer(String username, String password) {
        this.username = username;
        this.password = password;
        this.accountBalance = 0.0;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public double getAccountBalance() {
        return accountBalance;
    }

    public void setAccountBalance(double accountBalance) {
        this.accountBalance = accountBalance;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "username='" + username + '\'' +
                ", accountBalance=" + accountBalance +
                '}';
    }
}