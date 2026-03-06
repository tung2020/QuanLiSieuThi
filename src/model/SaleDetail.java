package model;

public class SaleDetail {
    private int saleDetailId;
    private int saleId;
    private int productId;
    private int quantity;
    private double unitPrice;

    public SaleDetail() {}

    public SaleDetail(int saleId, int productId, int quantity, double unitPrice) {
        this.saleId = saleId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getSaleDetailId() { return saleDetailId; }
    public void setSaleDetailId(int saleDetailId) { this.saleDetailId = saleDetailId; }

    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}

