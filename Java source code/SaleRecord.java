package pricehikealert;

/**
 * SaleRecord - one sale to a customer, at the selling price of that moment.
 */
public class SaleRecord {

    private String productId;
    private int quantity;
    private double unitPrice;
    private String date;

    public SaleRecord(String productId, int quantity, double unitPrice, String date) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.date = date;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public String getDate() {
        return date;
    }

    /** Total money received for this sale. */
    public double getTotal() {
        return quantity * unitPrice;
    }
}
