package pricehikealert;

import java.io.IOException;
import java.util.Scanner;

/**
 * ConsoleMenu - the text menu that reads input with Scanner.
 * It only shows things and reads input; every rule and calculation is done
 * by Store, ProfitAnalyzer, ReportGenerator and NegotiationAssistant.
 */
public class ConsoleMenu {

    private Scanner input;
    private Store store;
    private ProfitAnalyzer analyzer;
    private ReportGenerator reports;
    private NegotiationAssistant assistant;
    private User user;

    public ConsoleMenu(Store store, ProfitAnalyzer analyzer, ReportGenerator reports, NegotiationAssistant assistant) {
        this.input = new Scanner(System.in);
        this.store = store;
        this.analyzer = analyzer;
        this.reports = reports;
        this.assistant = assistant;
    }

    /** Runs login and menus until the user chooses to exit (or input ends). */
    public void run() {
        System.out.println("=== PriceHikeAlert: protect your profit from supplier price hikes ===");
        while (true) {
            user = login();
            if (user == null) {
                System.out.println("Goodbye.");
                return;
            }
            showMenuLoop();
        }
    }

    /** Asks for username and password. Returns null if the user types "exit". */
    private User login() {
        while (true) {
            System.out.println();
            String name = readText("Username (or exit): ");
            if (name.equalsIgnoreCase("exit")) {
                return null;
            }
            String password = readText("Password: ");
            try {
                User found = store.login(name, password);
                System.out.println("Welcome, " + found + ".");
                return found;
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /** Shows this user's menu (Owner and Staff get different items) until they log out. */
    private void showMenuLoop() {
        String[] all = User.getAllMenuItems();
        int allowed = user.getMenuOptions().length;
        while (true) {
            System.out.println();
            System.out.println("--- " + user.getRole() + " MENU ---");
            for (int i = 0; i < all.length; i++) {
                String lock = (i < allowed) ? "" : "  [Owner only]";
                System.out.println((i + 1) + ". " + all[i] + lock);
            }
            System.out.println("0. Log out");
            int choice = readInt("Choose: ");
            if (choice == 0) {
                return;
            }
            try {
                store.checkMenuAccess(user, choice);
                handleChoice(choice);
            } catch (PermissionDeniedException e) {
                System.out.println("Not allowed: " + e.getMessage());
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    /** Runs one menu item. Every custom exception is caught here and shown as a clear message. */
    private void handleChoice(int choice) {
        try {
            switch (choice) {
                case 1: recordPurchase(); break;
                case 2: recordSale(); break;
                case 3: viewStock(); break;
                case 4: addProduct(); break;
                case 5: addSupplier(); break;
                case 6: changePrice(); break;
                case 7: changeSettings(); break;
                case 8: viewAlerts(); break;
                case 9: viewProfitReport(); break;
                case 10: pricingSimulation(); break;
                case 11: askAI(); break;
                case 12: viewHistory(); break;
                default: System.out.println("Unknown choice.");
            }
        } catch (InvalidInputException e) {
            System.out.println("Invalid input: " + e.getMessage());
        } catch (InvalidPriceException e) {
            System.out.println("Invalid price: " + e.getMessage());
        } catch (InsufficientStockException e) {
            System.out.println("Not enough stock: " + e.getMessage());
        } catch (DuplicateIdException e) {
            System.out.println("Duplicate ID: " + e.getMessage());
        } catch (PermissionDeniedException e) {
            System.out.println("Not allowed: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Could not save to file: " + e.getMessage());
        }
    }

    // ---------- menu actions ----------

    /** Owner only: shows who logged in and who changed what, newest first. */
    private void viewHistory() throws PermissionDeniedException {
        HistoryRecord[] history = store.getHistory(user);
        if (history.length == 0) {
            System.out.println("No history yet.");
            return;
        }
        System.out.printf("%-17s %-10s %s%n", "Time", "User", "What was done");
        for (int i = 0; i < history.length; i++) {
            System.out.printf("%-17s %-10s %s%n", history[i].getTime(), history[i].getUsername(), history[i].getAction());
        }
    }

    private void recordPurchase() throws InvalidInputException, InvalidPriceException, IOException {
        listProducts();
        String productId = readText("Product ID: ");
        listSuppliers();
        String supplierId = readText("Supplier ID: ");
        int quantity = readInt("Quantity: ");
        double cost = readDouble("Unit cost (RM): ");
        store.recordPurchase(user, productId, supplierId, quantity, cost);
        System.out.println("Purchase saved. Stock of " + store.getProduct(productId).getName()
                + " is now " + store.getProduct(productId).getStock() + ".");
        CostAlert alert = analyzer.checkForAlert(store.getProduct(productId));
        if (alert != null && user.canManagePricing()) { // price hikes are for the Owner only
            System.out.printf("PRICE-HIKE ALERT: cost is %.1f%% above the earlier average (RM%.2f).%n",
                    alert.getIncreasePercent(), alert.getPreviousAverageCost());
        }
    }

    private void recordSale() throws InvalidInputException, InsufficientStockException, IOException {
        listProducts();
        String productId = readText("Product ID: ");
        int quantity = readInt("Quantity: ");
        SaleRecord sale = store.recordSale(user, productId, quantity);
        System.out.printf("Sale saved: %d x RM%.2f = RM%.2f%n", sale.getQuantity(), sale.getUnitPrice(), sale.getTotal());
    }

    /** Shows the stock, or only the products whose ID or name matches what the user types. */
    private void viewStock() {
        String keyword = readText("Search by name or ID (press Enter to show all): ");
        Product[] found = store.searchProducts(keyword);
        if (found.length == 0) {
            System.out.println("No product matches \"" + keyword + "\".");
            return;
        }
        printProducts(found, found.length);
    }

    private void addProduct() throws PermissionDeniedException, InvalidInputException, InvalidPriceException,
            DuplicateIdException, IOException {
        String name = readText("Product name: ");
        double price = readDouble("Selling price (RM): ");
        String id = store.createProduct(user, name, price);
        System.out.println("Product " + id + " added with 0 stock. Record a purchase to add stock.");
    }

    private void addSupplier() throws PermissionDeniedException, InvalidInputException, DuplicateIdException,
            IOException {
        String name = readText("Supplier name: ");
        String contact = readText("Contact (phone number, e.g. 012-3456789): ");
        String id = store.createSupplier(user, name, contact);
        System.out.println("Supplier " + id + " added.");
    }

    private void changePrice() throws PermissionDeniedException, InvalidInputException, InvalidPriceException,
            IOException {
        listProducts();
        String productId = readText("Product ID: ");
        Product product = store.getProduct(productId);
        if (analyzer.hasPurchases(product.getId())) {
            System.out.printf("Latest cost RM%.2f. Price for your %.1f%% target: RM%.2f%n",
                    analyzer.getLatestCost(product.getId()), store.getTargetMarginPercent(),
                    analyzer.suggestPrice(analyzer.getLatestCost(product.getId()), store.getTargetMarginPercent()));
        }
        double price = readDouble("New selling price (RM): ");
        store.changeSellingPrice(user, productId, price);
        System.out.printf("%s now sells at RM%.2f.%n", product.getName(), product.getSellingPrice());
    }

    private void changeSettings() throws PermissionDeniedException, InvalidPriceException, IOException {
        System.out.printf("Now: target margin %.1f%%, alert threshold %.1f%%%n",
                store.getTargetMarginPercent(), store.getAlertThresholdPercent());
        double target = readDouble("New target margin (%): ");
        double threshold = readDouble("New alert threshold (%): ");
        store.updateSettings(user, target, threshold);
        System.out.println("Settings saved.");
    }

    private void viewAlerts() throws IOException {
        System.out.println(reports.buildAlertReport());
        System.out.println("Saved to " + reports.saveAlertReport());
    }

    private void viewProfitReport() throws IOException {
        System.out.println(reports.buildProfitReport());
        System.out.println("Saved to " + reports.saveProfitReport());
    }

    private void pricingSimulation() throws InvalidInputException, InvalidPriceException {
        listProducts();
        Product product = store.getProduct(readText("Product ID: "));
        if (!analyzer.hasPurchases(product.getId())) {
            throw new InvalidInputException(product.getName() + " has no purchase yet, so its cost is unknown.");
        }
        double cost = analyzer.getLatestCost(product.getId());
        double target = readDouble("Target margin to test (%): ");
        double price = analyzer.suggestPrice(cost, target);
        System.out.printf("Cost RM%.2f, current price RM%.2f (margin %.1f%%).%n",
                cost, product.getSellingPrice(), analyzer.getMarginPercent(product));
        System.out.printf("To reach %.1f%% margin, sell at RM%.2f (RM%+.2f vs now).%n",
                target, price, price - product.getSellingPrice());
    }

    private void askAI() throws InvalidInputException {
        CostAlert[] alerts = analyzer.getAllAlerts();
        if (alerts.length == 0) {
            System.out.println("No price-hike alerts right now.");
            return;
        }
        for (int i = 0; i < alerts.length; i++) {
            System.out.printf("%d. %s (+%.1f%%)%n", i + 1, alerts[i].getProduct().getName(), alerts[i].getIncreasePercent());
        }
        int pick = readInt("Which alert? ");
        if (pick < 1 || pick > alerts.length) {
            throw new InvalidInputException("Please choose from 1 to " + alerts.length + ".");
        }
        for (int i = 0; i < NegotiationAssistant.LANGUAGES.length; i++) {
            System.out.println((i + 1) + ". " + NegotiationAssistant.LANGUAGES[i]);
        }
        int language = readInt("Message language: ");
        System.out.println("Asking the AI...");
        try {
            String[] result = assistant.explain(alerts[pick - 1], language - 1, user);
            System.out.println("\nWHAT HAPPENED:\n" + result[0]);
            System.out.println("\nMESSAGE FOR YOUR SUPPLIER:\n" + result[1]);
        } catch (AIServiceException e) {
            System.out.println("AI is not available right now: " + e.getMessage());
            System.out.println("Alerts, reports and pricing simulation still work without AI.");
        }
    }

    // ---------- listing helpers ----------

    private void listProducts() {
        printProducts(store.getProducts(), store.getProductCount());
    }

    private void printProducts(Product[] list, int count) {
        System.out.printf("%-6s %-24s %9s %6s%n", "ID", "Product", "Price", "Stock");
        for (int i = 0; i < count; i++) {
            Product p = list[i];
            System.out.printf("%-6s %-24s %9.2f %6d%n", p.getId(), p.getName(), p.getSellingPrice(), p.getStock());
        }
    }

    private void listSuppliers() {
        for (int i = 0; i < store.getSupplierCount(); i++) {
            Supplier s = store.getSuppliers()[i];
            System.out.println(s.getId() + "  " + s.getName() + "  " + s.getContact());
        }
    }

    // ---------- safe input helpers: bad typing asks again instead of crashing ----------

    /**
     * Reads one line of text. If the input has ended (e.g. Ctrl+D), the program closes;
     * nothing is lost because every change was already saved when it was made.
     */
    private String readText(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            System.out.println();
            System.out.println("Input ended. Goodbye.");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    /** Reads a whole number, asking again until it is valid. */
    private int readInt(String prompt) {
        while (true) {
            String text = readText(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please type a whole number, e.g. 5.");
            }
        }
    }

    /** Reads a number such as 12.50, asking again until it is valid. */
    private double readDouble(String prompt) {
        while (true) {
            String text = readText(prompt);
            try {
                double value = Double.parseDouble(text);
                // parseDouble also accepts "NaN" and "Infinity", which are not real prices.
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    throw new NumberFormatException();
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please type a number, e.g. 12.50.");
            }
        }
    }
}
