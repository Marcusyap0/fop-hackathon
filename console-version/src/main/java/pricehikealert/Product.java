package pricehikealert;

/**
 * Product - one item the shop sells, with its selling price and current stock.
 * The cost price is not stored here: it comes from the latest PurchaseRecord.
 */
public class Product {

    private String id;
    private String name;
    private double sellingPrice;
    private int stock;

    public Product(String id, String name, double sellingPrice, int stock) {
        this.id = id;
        this.name = name;
        this.sellingPrice = sellingPrice;
        this.stock = stock;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public int getStock() {
        return stock;
    }

    /** Changes the selling price. Store checks the user's permission and the value first. */
    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    /** Adds units to stock, e.g. after a purchase. */
    public void addStock(int quantity) {
        stock = stock + quantity;
    }

    /**
     * Takes units out of stock for a sale.
     * Throws InsufficientStockException if there are not enough units.
     */
    public void removeStock(int quantity) throws InsufficientStockException {
        if (quantity > stock) {
            throw new InsufficientStockException("Not enough stock for " + name
                    + ": only " + stock + " left, tried to sell " + quantity + ".");
        }
        stock = stock - quantity;
    }

    @Override
    public String toString() {
        return id + " " + name;
    }
}
