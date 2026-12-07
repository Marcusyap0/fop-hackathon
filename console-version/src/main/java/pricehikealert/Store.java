package pricehikealert;

import java.io.IOException;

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
    /** Most units one delivery may add, so stock can never grow past what an int can hold. */
    public static final int MAX_DELIVERY = 100000;
    public static final int MAX_HISTORY = 5000;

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
    // Who saved the newest purchase / sale in this run, so Staff can undo only their own last record.
    private String lastPurchaseBy = "";
    private String lastSaleBy = "";

    /** Who logged in and who changed what, oldest first. */
    private HistoryRecord[] history = new HistoryRecord[MAX_HISTORY];
    private int historyCount = 0;

    /** Target profit margin in percent; products below it are flagged in the report. */
    private double targetMarginPercent = 20;
    /** A product is alerted when its latest cost is this many percent above its earlier average. */
    private double alertThresholdPercent = 10;

    /** Where the data is saved; null means "do not save" (used by tests). */
    private FileManager files;

    /** Creates an empty store that is never saved to disk. */
    public Store() {
        this.files = null;
    }

    /** Creates a store, loads it from the FileManager's files, and saves there after every change. */
    public Store(FileManager files) {
        this.files = files;
        files.loadAll(this);
    }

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

    /**
     * Search: the products whose ID or name contains the keyword (not case-sensitive).
     * An empty keyword returns every product. The first loop counts the matches,
     * the second fills an array of exactly that size.
     */
    public Product[] searchProducts(String keyword) {
        String key = (keyword == null) ? "" : keyword.trim().toLowerCase();
        int count = 0;
        for (int i = 0; i < productCount; i++) {
            if (matches(products[i], key)) {
                count++;
            }
        }
        Product[] result = new Product[count];
        int next = 0;
        for (int i = 0; i < productCount; i++) {
            if (matches(products[i], key)) {
                result[next] = products[i];
                next++;
            }
        }
        return result;
    }

    private boolean matches(Product product, String key) {
        return product.getId().toLowerCase().contains(key) || product.getName().toLowerCase().contains(key);
    }

    /** The next free product ID, e.g. P007 when P006 is the biggest, so nobody has to type an ID. */
    public String nextProductId() {
        int biggest = 0;
        for (int i = 0; i < productCount; i++) {
            biggest = Math.max(biggest, idNumber(products[i].getId(), "P"));
        }
        return String.format("P%03d", biggest + 1);
    }

    /**
     * The next free supplier ID, e.g. S004 when S003 is the biggest. Purchases are checked too, so a deleted
     * supplier's ID is never given to a new supplier (its old purchases would look like the new one's).
     */
    public String nextSupplierId() {
        int biggest = 0;
        for (int i = 0; i < supplierCount; i++) {
            biggest = Math.max(biggest, idNumber(suppliers[i].getId(), "S"));
        }
        for (int i = 0; i < purchaseCount; i++) {
            biggest = Math.max(biggest, idNumber(purchases[i].getSupplierId(), "S"));
        }
        return String.format("S%03d", biggest + 1);
    }

    /** The number part of an ID such as P012 (gives 12), or 0 if the ID has another form. */
    private int idNumber(String id, String prefix) {
        if (!id.toUpperCase().startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(prefix.length()));
        } catch (NumberFormatException e) {
            return 0;
        }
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

    /**
     * Stores a history record. When the history is full the oldest record is dropped,
     * so a full history never stops a sale or a login.
     */
    public void addHistoryRecord(HistoryRecord record) {
        if (historyCount == MAX_HISTORY) {
            for (int i = 1; i < historyCount; i++) {
                history[i - 1] = history[i];
            }
            historyCount--;
        }
        history[historyCount] = record;
        historyCount++;
    }

    /** Adds "user did action" to the history with the current Malaysia time (the web server runs in UTC). */
    private void log(User user, String action) {
        String time = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Kuala_Lumpur"))
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        addHistoryRecord(new HistoryRecord(time, user.getUsername(), action));
    }

    /** Money as text, e.g. "RM26.00". */
    private static String rm(double amount) {
        return String.format("RM%.2f", amount);
    }

    // ---------- business rules (used by the text menu and the GUI) ----------

    /** Returns today's date as text, e.g. "2026-12-02". */
    private String today() {
        return java.time.LocalDate.now().toString();
    }

    /** Longest name or contact allowed, so reports and tables stay readable. */
    public static final int MAX_TEXT_LENGTH = 60;

    /**
     * Checks a piece of text typed by the user: it must not be empty and must not contain "|",
     * because "|" separates the fields in the data files.
     */
    public static void checkText(String label, String value) throws InvalidInputException {
        if (value == null || value.trim().length() == 0) {
            throw new InvalidInputException(label + " cannot be empty.");
        }
        if (value.indexOf(FileManager.SEPARATOR) >= 0) {
            throw new InvalidInputException(label + " cannot contain the character |");
        }
        if (value.trim().length() > MAX_TEXT_LENGTH) {
            throw new InvalidInputException(label + " is too long (at most " + MAX_TEXT_LENGTH + " characters).");
        }
    }

    /**
     * Reads a whole number typed by the user, e.g. "5". Only the digits 0-9 are allowed (at most 9),
     * so "+5", "5.0", "1e3" or "abc" are refused with a clear message instead of being guessed.
     * A leading "-" is let through so the range check after it can say "must be more than 0".
     */
    public static int parseWholeNumber(String label, String text) throws InvalidInputException {
        String value = text == null ? "" : text.trim();
        int sign = 1;
        if (value.startsWith("-")) {
            sign = -1;
            value = value.substring(1);
        }
        if (value.length() == 0 || value.length() > 9) {
            throw new InvalidInputException(label + " must be a whole number, e.g. 5.");
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                throw new InvalidInputException(label + " must be a whole number, e.g. 5.");
            }
        }
        return sign * Integer.parseInt(value);
    }

    /**
     * Reads an amount or percentage typed by the user, e.g. "12.50": digits, then at most one "."
     * followed by 1 or 2 digits, and at most 7 digits before the ".". Java's own parseDouble would
     * also accept "1e3", "5d", "0x1p3" or "NaN", so every character is checked here first.
     * A leading "-" is let through so the price check after it can throw InvalidPriceException.
     */
    public static double parseDecimal(String label, String text) throws InvalidInputException {
        String value = text == null ? "" : text.trim();
        double sign = 1;
        if (value.startsWith("-")) {
            sign = -1;
            value = value.substring(1);
        }
        String message = label + " must be a number with at most 2 decimal places, e.g. 12.50.";
        int dot = value.indexOf('.');
        String whole = dot < 0 ? value : value.substring(0, dot);
        String fraction = dot < 0 ? "" : value.substring(dot + 1);
        if (whole.length() == 0 || whole.length() > 7 || (dot >= 0 && (fraction.length() == 0 || fraction.length() > 2))) {
            throw new InvalidInputException(message);
        }
        String digits = whole + fraction;
        for (int i = 0; i < digits.length(); i++) {
            char c = digits.charAt(i);
            if (c < '0' || c > '9') {
                throw new InvalidInputException(message);
            }
        }
        return sign * Double.parseDouble(value);
    }

    /**
     * Checks a phone number: only digits, spaces, "-" and a leading "+", with 7 to 15 digits
     * (for example 012-3456789 or +60 3-4123 4567). Letters like "HAHAHA" are rejected.
     */
    public static void checkPhone(String value) throws InvalidInputException {
        checkText("Contact", value);
        String phone = value.trim();
        int digits = 0;
        for (int i = 0; i < phone.length(); i++) {
            char c = phone.charAt(i);
            if (c >= '0' && c <= '9') {
                digits++;
            } else if (!(c == '-' || c == ' ' || (c == '+' && i == 0))) {
                throw new InvalidInputException("Contact must be a phone number (digits only, like 012-3456789).");
            }
        }
        if (digits < 7 || digits > 15) {
            throw new InvalidInputException("Contact must have 7 to 15 digits.");
        }
    }

    /** Throws PermissionDeniedException unless the user is allowed to manage pricing. */
    private void requirePricingPermission(User user, String action) throws PermissionDeniedException {
        if (!user.canManagePricing()) {
            throw new PermissionDeniedException("Only the Owner can " + action + ".");
        }
    }

    /**
     * Checks that the user may open menu item number itemNumber (counting from 1).
     * Each user type decides its own menu, so this works for any User subclass.
     */
    public void checkMenuAccess(User user, int itemNumber) throws PermissionDeniedException, InvalidInputException {
        String[] all = User.getAllMenuItems();
        if (itemNumber < 1 || itemNumber > all.length) {
            throw new InvalidInputException("Please choose a number from 1 to " + all.length + ".");
        }
        if (itemNumber > user.getMenuOptions().length) {
            throw new PermissionDeniedException("Only the Owner can use \"" + all[itemNumber - 1] + "\".");
        }
    }

    /** Returns the product with this ID, or throws InvalidInputException if it does not exist. */
    public Product getProduct(String id) throws InvalidInputException {
        Product product = findProduct(id);
        if (product == null) {
            throw new InvalidInputException("No product with ID " + id + ".");
        }
        return product;
    }

    /** Returns the supplier with this ID, or throws InvalidInputException if it does not exist. */
    public Supplier getSupplier(String id) throws InvalidInputException {
        Supplier supplier = findSupplier(id);
        if (supplier == null) {
            throw new InvalidInputException("No supplier with ID " + id + ".");
        }
        return supplier;
    }

    /** Returns the user if the username and password match, otherwise throws. */
    public User login(String username, String password) throws InvalidInputException {
        User user = findUser(username);
        if (user == null || !user.checkPassword(password)) {
            throw new InvalidInputException("Wrong username or password.");
        }
        log(user, "Logged in");
        try {
            save();
        } catch (IOException e) {
            // the login still works; only this history line is not on disk yet
        }
        return user;
    }

    /**
     * Records a delivery from a supplier: saves the purchase and adds the units to stock.
     * Anyone (Owner or Staff) may do this; the history records who did it.
     */
    public void recordPurchase(User user, String productId, String supplierId, int quantity, double unitCost)
            throws InvalidInputException, InvalidPriceException, IOException {
        Product product = getProduct(productId);
        if (supplierId == null || supplierId.trim().length() == 0) {
            throw new InvalidInputException("Choose a supplier.");
        }
        getSupplier(supplierId);
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be more than 0.");
        }
        if (quantity > MAX_DELIVERY || product.getStock() > MAX_DELIVERY * 100 - quantity) {
            throw new InvalidInputException("Quantity is too large (at most " + MAX_DELIVERY + " per delivery).");
        }
        if (unitCost <= 0) {
            throw new InvalidPriceException("Unit cost must be more than RM0.");
        }
        addPurchaseRecord(new PurchaseRecord(product.getId(), supplierId.toUpperCase(), quantity, unitCost, today()));
        product.addStock(quantity);
        lastPurchaseBy = user.getUsername();
        log(user, "Purchase: " + quantity + " x " + product.getName() + " (" + product.getId() + ") from "
                + supplierLabel(supplierId) + " at " + rm(unitCost) + " each");
        save();
    }

    /**
     * Cancels a purchase that was keyed in wrongly: removes the record and takes its units back out of stock.
     * The Owner may cancel any purchase; Staff only the one they have just saved. The record at
     * {@code index} must still match product, supplier, quantity and cost, so a record that moved is never removed.
     * The original history line stays, and a "Cancelled purchase" line is added under the user's name.
     */
    public void cancelPurchase(User user, int index, String productId, String supplierId, int quantity, double unitCost)
            throws InvalidInputException, InsufficientStockException, PermissionDeniedException, IOException {
        if (index < 0 || index >= purchaseCount || !purchases[index].getProductId().equalsIgnoreCase(productId)
                || !purchases[index].getSupplierId().equalsIgnoreCase(supplierId)
                || purchases[index].getQuantity() != quantity || Math.abs(purchases[index].getUnitCost() - unitCost) > 0.001) {
            throw new InvalidInputException("That purchase was not found. It may already be cancelled.");
        }
        boolean ownLastRecord = index == purchaseCount - 1 && user.getUsername().equals(lastPurchaseBy);
        if (!user.canManagePricing() && !ownLastRecord) {
            throw new PermissionDeniedException("Staff can only undo the purchase they have just saved. Ask the Owner to cancel older ones.");
        }
        PurchaseRecord record = purchases[index];
        Product product = getProduct(record.getProductId());
        if (product.getStock() < record.getQuantity()) {
            throw new InsufficientStockException("Cannot cancel: " + record.getQuantity() + " x " + product.getName()
                    + " were bought, but only " + product.getStock() + " are left (the rest were sold).");
        }
        product.removeStock(record.getQuantity());
        for (int i = index; i < purchaseCount - 1; i++) { // close the gap so the order (and "latest cost") stays right
            purchases[i] = purchases[i + 1];
        }
        purchaseCount--;
        purchases[purchaseCount] = null;
        if (index == purchaseCount) {
            lastPurchaseBy = "";
        }
        log(user, "Cancelled purchase: " + record.getQuantity() + " x " + product.getName() + " (" + product.getId()
                + ") from " + supplierLabel(record.getSupplierId()) + " at " + rm(record.getUnitCost()) + " on " + record.getDate());
        save();
    }

    /** "Borong Jaya Trading (S001)" for the history; just the ID if that supplier is missing, so logging never fails. */
    private String supplierLabel(String supplierId) {
        try {
            return getSupplier(supplierId).getName() + " (" + supplierId.toUpperCase() + ")";
        } catch (InvalidInputException e) {
            return supplierId.toUpperCase();
        }
    }

    /**
     * Cancels a sale that was keyed in wrongly: removes the record and puts its units back in stock.
     * Same rules as cancelPurchase; the record must still match product, quantity and date.
     */
    public void cancelSale(User user, int index, String productId, int quantity, String date)
            throws InvalidInputException, PermissionDeniedException, IOException {
        if (index < 0 || index >= saleCount || !sales[index].getProductId().equalsIgnoreCase(productId)
                || sales[index].getQuantity() != quantity || !sales[index].getDate().equals(date)) {
            throw new InvalidInputException("That sale was not found. It may already be cancelled.");
        }
        boolean ownLastRecord = index == saleCount - 1 && user.getUsername().equals(lastSaleBy);
        if (!user.canManagePricing() && !ownLastRecord) {
            throw new PermissionDeniedException("Staff can only undo the sale they have just saved. Ask the Owner to cancel older ones.");
        }
        SaleRecord record = sales[index];
        Product product = getProduct(record.getProductId());
        product.addStock(record.getQuantity());
        for (int i = index; i < saleCount - 1; i++) {
            sales[i] = sales[i + 1];
        }
        saleCount--;
        sales[saleCount] = null;
        if (index == saleCount) {
            lastSaleBy = "";
        }
        log(user, "Cancelled sale: " + record.getQuantity() + " x " + product.getName() + " (" + product.getId()
                + ") at " + rm(record.getUnitPrice()) + " on " + record.getDate());
        save();
    }

    /**
     * Records a sale at the product's current selling price.
     * Throws InsufficientStockException if there is not enough stock.
     */
    public SaleRecord recordSale(User user, String productId, int quantity)
            throws InvalidInputException, InsufficientStockException, IOException {
        Product product = getProduct(productId);
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be more than 0.");
        }
        if (saleCount == MAX_RECORDS) {
            throw new InvalidInputException("Sales history is full (limit " + MAX_RECORDS + ").");
        }
        product.removeStock(quantity); // throws if not enough stock, before anything is changed
        SaleRecord sale = new SaleRecord(product.getId(), quantity, product.getSellingPrice(), today());
        addSaleRecord(sale);
        lastSaleBy = user.getUsername();
        log(user, "Sale: " + quantity + " x " + product.getName() + " (" + product.getId() + ") at "
                + rm(sale.getUnitPrice()) + " each");
        save();
        return sale;
    }

    /** Owner only: adds a new product with zero stock. */
    public void createProduct(User user, String id, String name, double sellingPrice)
            throws PermissionDeniedException, InvalidInputException, InvalidPriceException,
            DuplicateIdException, IOException {
        requirePricingPermission(user, "add products");
        checkText("Product ID", id);
        checkText("Product name", name);
        if (sellingPrice <= 0) {
            throw new InvalidPriceException("Selling price must be more than RM0.");
        }
        addProduct(new Product(id.trim().toUpperCase(), name.trim(), sellingPrice, 0));
        log(user, "Added product " + id.trim().toUpperCase() + " " + name.trim() + " at " + rm(sellingPrice));
        save();
    }

    /** Owner only: adds a new product with the next free ID (see nextProductId). Returns that ID. */
    public String createProduct(User user, String name, double sellingPrice)
            throws PermissionDeniedException, InvalidInputException, InvalidPriceException,
            DuplicateIdException, IOException {
        String id = nextProductId();
        createProduct(user, id, name, sellingPrice);
        return id;
    }

    /** Owner only: adds a new supplier with the next free ID (see nextSupplierId). Returns that ID. */
    public String createSupplier(User user, String name, String contact)
            throws PermissionDeniedException, InvalidInputException, DuplicateIdException, IOException {
        String id = nextSupplierId();
        createSupplier(user, id, name, contact);
        return id;
    }

    /** Owner only: adds a new supplier. */
    public void createSupplier(User user, String id, String name, String contact)
            throws PermissionDeniedException, InvalidInputException, DuplicateIdException, IOException {
        requirePricingPermission(user, "add suppliers");
        checkText("Supplier ID", id);
        checkText("Supplier name", name);
        checkPhone(contact);
        addSupplier(new Supplier(id.trim().toUpperCase(), name.trim(), contact.trim()));
        log(user, "Added supplier " + id.trim().toUpperCase() + " " + name.trim());
        save();
    }

    /** Owner only: changes a product's selling price. */
    public void changeSellingPrice(User user, String productId, double newPrice)
            throws PermissionDeniedException, InvalidInputException, InvalidPriceException, IOException {
        requirePricingPermission(user, "change selling prices");
        Product product = getProduct(productId);
        if (newPrice <= 0) {
            throw new InvalidPriceException("Selling price must be more than RM0.");
        }
        log(user, "Price of " + product.getName() + " (" + product.getId() + "): "
                + rm(product.getSellingPrice()) + " -> " + rm(newPrice));
        product.setSellingPrice(newPrice);
        save();
    }

    /** Owner only: sets the target margin (0 to 99%) and the alert threshold (more than 0%). */
    public void updateSettings(User user, double targetMarginPercent, double alertThresholdPercent)
            throws PermissionDeniedException, InvalidPriceException, IOException {
        requirePricingPermission(user, "change the target margin and alert threshold");
        if (targetMarginPercent < 0 || targetMarginPercent >= 100) {
            throw new InvalidPriceException("Target margin must be from 0% to below 100%.");
        }
        if (alertThresholdPercent <= 0 || alertThresholdPercent > 1000) {
            throw new InvalidPriceException("Alert threshold must be more than 0% and at most 1000%.");
        }
        if (targetMarginPercent != this.targetMarginPercent || alertThresholdPercent != this.alertThresholdPercent) {
            log(user, String.format("Settings: target margin %.1f%% -> %.1f%%, alert threshold %.1f%% -> %.1f%%",
                    this.targetMarginPercent, targetMarginPercent, this.alertThresholdPercent, alertThresholdPercent));
        } // saving the same values again is not a change, so it is not logged
        this.targetMarginPercent = targetMarginPercent;
        this.alertThresholdPercent = alertThresholdPercent;
        save();
    }

    /**
     * Owner only: replaces all data with the clean demo data from demoFolder and loads it again.
     * Used before a live demo, after visitors have changed things.
     */
    public void resetToDemo(User user, String demoFolder) throws PermissionDeniedException, IOException {
        requirePricingPermission(user, "reset the demo data");
        if (files == null) {
            return;
        }
        files.copyAllFrom(demoFolder);
        userCount = 0;
        productCount = 0;
        supplierCount = 0;
        purchaseCount = 0;
        saleCount = 0;
        lastPurchaseBy = "";
        lastSaleBy = "";
        historyCount = 0; // the demo starts with an empty history ...
        files.loadAll(this);
        log(user, "Reset demo data"); // ... whose first line says who reset it
        save();
    }

    /**
     * Owner only: removes a product that the shop no longer sells, together with its purchase and sale
     * records (every report looks the product up, so no record may point to a missing product).
     * The history keeps its lines, and one more line says what was deleted.
     */
    public void deleteProduct(User user, String productId)
            throws PermissionDeniedException, InvalidInputException, IOException {
        requirePricingPermission(user, "delete products");
        Product product = getProduct(productId);
        int keptPurchases = 0;
        for (int i = 0; i < purchaseCount; i++) {
            if (!purchases[i].getProductId().equalsIgnoreCase(product.getId())) {
                purchases[keptPurchases] = purchases[i];
                keptPurchases++;
            }
        }
        int removedPurchases = purchaseCount - keptPurchases;
        for (int i = keptPurchases; i < purchaseCount; i++) {
            purchases[i] = null;
        }
        purchaseCount = keptPurchases;
        int keptSales = 0;
        for (int i = 0; i < saleCount; i++) {
            if (!sales[i].getProductId().equalsIgnoreCase(product.getId())) {
                sales[keptSales] = sales[i];
                keptSales++;
            }
        }
        int removedSales = saleCount - keptSales;
        for (int i = keptSales; i < saleCount; i++) {
            sales[i] = null;
        }
        saleCount = keptSales;
        if (removedPurchases > 0) {
            lastPurchaseBy = ""; // the records moved, so Staff "undo my last one" no longer points to the right record
        }
        if (removedSales > 0) {
            lastSaleBy = "";
        }
        removeProductFromArray(product);
        log(user, "Deleted product " + product.getId() + " " + product.getName() + " with "
                + removedPurchases + " purchases and " + removedSales + " sales");
        save();
    }

    private void removeProductFromArray(Product product) {
        for (int i = 0; i < productCount; i++) {
            if (products[i] == product) {
                for (int j = i; j < productCount - 1; j++) {
                    products[j] = products[j + 1];
                }
                productCount--;
                products[productCount] = null;
                return;
            }
        }
    }

    /**
     * Owner only: removes a supplier the shop stopped buying from (e.g. it closed down).
     * Its old purchases stay, because they are still the true cost history of each product;
     * screens show the supplier's ID for them, and it is never suggested as the cheapest supplier again.
     */
    public void deleteSupplier(User user, String supplierId)
            throws PermissionDeniedException, InvalidInputException, IOException {
        requirePricingPermission(user, "delete suppliers");
        Supplier supplier = getSupplier(supplierId);
        for (int i = 0; i < supplierCount; i++) {
            if (suppliers[i] == supplier) {
                for (int j = i; j < supplierCount - 1; j++) {
                    suppliers[j] = suppliers[j + 1];
                }
                supplierCount--;
                suppliers[supplierCount] = null;
                break;
            }
        }
        log(user, "Deleted supplier " + supplier.getId() + " " + supplier.getName());
        save();
    }

    /**
     * Owner only: empties the shop (products, suppliers, purchases, sales and history) so a real shop
     * can start from zero. Users and settings stay, so the Owner can still log in.
     */
    public void clearAllData(User user) throws PermissionDeniedException, IOException {
        requirePricingPermission(user, "clear all data");
        for (int i = 0; i < productCount; i++) {
            products[i] = null;
        }
        for (int i = 0; i < supplierCount; i++) {
            suppliers[i] = null;
        }
        for (int i = 0; i < purchaseCount; i++) {
            purchases[i] = null;
        }
        for (int i = 0; i < saleCount; i++) {
            sales[i] = null;
        }
        productCount = 0;
        supplierCount = 0;
        purchaseCount = 0;
        saleCount = 0;
        lastPurchaseBy = "";
        lastSaleBy = "";
        historyCount = 0; // the history starts again too ...
        log(user, "Cleared all shop data"); // ... and its first line says who cleared it
        save();
    }

    /** Owner only: the history, newest first. */
    public HistoryRecord[] getHistory(User user) throws PermissionDeniedException {
        requirePricingPermission(user, "view the history");
        HistoryRecord[] newestFirst = new HistoryRecord[historyCount];
        for (int i = 0; i < historyCount; i++) {
            newestFirst[i] = history[historyCount - 1 - i];
        }
        return newestFirst;
    }

    /** Writes everything to the data files, if this store was opened with a FileManager. */
    public void save() throws IOException {
        if (files != null) {
            files.saveAll(this);
        }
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

    /** The history array, oldest first, for saving. Screens use getHistory(user). */
    public HistoryRecord[] getHistoryRecords() {
        return history;
    }

    public int getHistoryCount() {
        return historyCount;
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
