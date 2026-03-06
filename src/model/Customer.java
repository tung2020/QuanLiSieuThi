package model;

public class Customer {
    private int customerId;
    private String customerName;
    private String phone;
    private int points;

    public Customer() {}

    public Customer(String customerName, String phone) {
        this.customerName = customerName;
        this.phone = phone;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}

