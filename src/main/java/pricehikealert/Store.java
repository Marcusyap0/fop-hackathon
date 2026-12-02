package pricehikealert;

/**
 * Store - holds all the shop's data in plain arrays, each with its own counter,
 * plus the owner's settings. Every screen (text menu or GUI) works through this class.
 * Searching and adding are done with simple loops; no Java collections are used.
 */
public class Store {

    public static final int MAX_USERS = 50;
    public static final int MAX_PRODUCTS = 200;
    public static final int MAX_SUPPLIERS = 100;
    public static final int MAX_RECORDS = 5000;

    private User[] users = new User[MAX_USERS];
    private int userCount = 0;

    private Product[] products = new Product[MAX_PRODUCTS];
    private int productCount = 0;

    private Supplier[] suppliers = new Supplier[MAX_SUPPLIERS];
    private int supplierCount = 0;

    private PurchaseRecord[] purchases = new PurchaseRecord[MAX_RECORDS];
    private int purchaseCount = 0;

    private SaleRecord[] sales = new SaleRecord[MAX_RECORDS];
    private int saleCount = 0;

    /** Target profit margin in percent; products below it are flagged in the report. */
    private double targetMarginPercent = 20;
    /** A product is alerted when its latest cost is this many percent above its earlier average. */
    private double alertThresholdPercent = 10;

    // ---------- finding things (linear search with a loop) ----------

    /** Returns the user with this username, or null if there is none. */
    public User findUser(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equalsIgnoreCase(username)) {
                return users[i];
            }
        }
        return null;
    }

    /** Returns the product with this ID, or null if there is none. */
    public Product findProduct(String id) {
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().equalsIgnoreCase(id)) {
                return products[i];
            }
        }
        return null;
    }

    /** Returns the supplier with this ID, or null if there is none. */
    public Supplier findSupplier(String id) {
        for (int i = 0; i < supplierCount; i++) {
            if (suppliers[i].getId().equalsIgnoreCase(id)) {
                return suppliers[i];
            }
        }
        return null;
    }

    // ---------- adding things (used when loading files and by the menus) ----------

    /** Adds a user. Throws if the username is taken or the array is full. */
    public void addUser(User user) throws DuplicateIdException, InvalidInputException {
        if (findUser(user.getUsername()) != null) {
            throw new DuplicateIdException("Username already exists: " + user.getUsername());
        }
        if (userCount == MAX_USERS) {
            throw new InvalidInputException("Cannot add more users (limit " + MAX_USERS + ").");
        }
        users[userCount] = user;
        userCount++;
    }

    /** Adds a product. Throws if the ID is taken or the array is full. */
    public void addProduct(Product product) throws DuplicateIdException, InvalidInputException {
        if (findProduct(product.getId()) != null) {
            throw new DuplicateIdException("Product ID already exists: " + product.getId());
        }
        if (productCount == MAX_PRODUCTS) {
            throw new InvalidInputException("Cannot add more products (limit " + MAX_PRODUCTS + ").");
        }
        products[productCount] = product;
        productCount++;
    }

    /** Adds a supplier. Throws if the ID is taken or the array is full. */
    public void addSupplier(Supplier supplier) throws DuplicateIdException, InvalidInputException {
        if (findSupplier(supplier.getId()) != null) {
            throw new DuplicateIdException("Supplier ID already exists: " + supplier.getId());
        }
        if (supplierCount == MAX_SUPPLIERS) {
            throw new InvalidInputException("Cannot add more suppliers (limit " + MAX_SUPPLIERS + ").");
        }
        suppliers[supplierCount] = supplier;
        supplierCount++;
    }

    /** Stores a purchase record as it is (no stock change). Used when loading from file. */
    public void addPurchaseRecord(PurchaseRecord record) throws InvalidInputException {
        if (purchaseCount == MAX_RECORDS) {
            throw new InvalidInputException("Purchase history is full (limit " + MAX_RECORDS + ").");
        }
        purchases[purchaseCount] = record;
        purchaseCount++;
    }

    /** Stores a sale record as it is (no stock change). Used when loading from file. */
    public void addSaleRecord(SaleRecord record) throws InvalidInputException {
        if (saleCount == MAX_RECORDS) {
            throw new InvalidInputException("Sales history is full (limit " + MAX_RECORDS + ").");
        }
        sales[saleCount] = record;
        saleCount++;
    }

    // ---------- getters for the arrays and counters ----------

    public User[] getUsers() {
        return users;
    }

    public int getUserCount() {
        return userCount;
    }

    public Product[] getProducts() {
        return products;
    }

    public int getProductCount() {
        return productCount;
    }

    public Supplier[] getSuppliers() {
        return suppliers;
    }

    public int getSupplierCount() {
        return supplierCount;
    }

    public PurchaseRecord[] getPurchases() {
        return purchases;
    }

    public int getPurchaseCount() {
        return purchaseCount;
    }

    public SaleRecord[] getSales() {
        return sales;
    }

    public int getSaleCount() {
        return saleCount;
    }

    public double getTargetMarginPercent() {
        return targetMarginPercent;
    }

    public double getAlertThresholdPercent() {
        return alertThresholdPercent;
    }

    /** Sets both settings without a permission check. Only FileManager uses this when loading. */
    public void loadSettings(double targetMarginPercent, double alertThresholdPercent) {
        this.targetMarginPercent = targetMarginPercent;
        this.alertThresholdPercent = alertThresholdPercent;
    }
}
