import java.io.Serializable;

/**
 * Prescription class - Represents a customer prescription
 * Links customer to medicines prescribed
 */
public class Prescription implements Serializable {
    private String prescriptionId;
    private String customerName;
    private String medicineName;
    private int quantity;
    private String date;
    private String doctorName;

    public Prescription(String prescriptionId, String customerName, String medicineName,
                        int quantity, String date, String doctorName) {
        this.prescriptionId = prescriptionId;
        this.customerName = customerName;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.date = date;
        this.doctorName = doctorName;
    }

    // Getters and Setters
    public String getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(String prescriptionId) {
        this.prescriptionId = prescriptionId;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    @Override
    public String toString() {
        return "Prescription{" +
                "prescriptionId='" + prescriptionId + '\'' +
                ", customerName='" + customerName + '\'' +
                ", medicineName='" + medicineName + '\'' +
                ", quantity=" + quantity +
                ", date='" + date + '\'' +
                ", doctorName='" + doctorName + '\'' +
                '}';
    }
}