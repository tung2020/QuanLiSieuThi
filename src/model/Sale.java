package model;
import java.util.Date;

public class Sale {
    private int saleId;
    private int customerId;
    private int employeeId;
    private double totalAmount;
    private Date saleDate;

    public Sale() {}

    public Sale(int customerId, int employeeId, double totalAmount) {
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.totalAmount = totalAmount;
    }

    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public Date getSaleDate() { return saleDate; }
    public void setSaleDate(Date saleDate) { this.saleDate = saleDate; }
}
