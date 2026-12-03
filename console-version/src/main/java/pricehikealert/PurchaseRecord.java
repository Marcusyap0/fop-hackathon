package pricehikealert;

/**
 * PurchaseRecord - one delivery bought from a supplier.
 * Records are kept in the order they were entered, so the last one
 * for a product is its "latest cost".
 */
public class PurchaseRecord {

    private String productId;
    private String supplierId;
    private int quantity;
    private double unitCost;
    private String date;

    public PurchaseRecord(String productId, String supplierId, int quantity, double unitCost, String date) {
        this.productId = productId;
        this.supplierId = supplierId;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.date = date;
    }

    public String getProductId() {
        return productId;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitCost() {
        return unitCost;
    }

    public String getDate() {
        return date;
    }

    /** Total paid for this delivery. */
    public double getTotalCost() {
        return quantity * unitCost;
    }
}
