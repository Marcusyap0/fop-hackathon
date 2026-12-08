package pricehikealert.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.util.Scanner;
import java.util.UUID;
import pricehikealert.AIHelper;
import pricehikealert.AIServiceException;
import pricehikealert.CostAlert;
import pricehikealert.DuplicateIdException;
import pricehikealert.FileManager;
import pricehikealert.HistoryRecord;
import pricehikealert.InsufficientStockException;
import pricehikealert.InvalidInputException;
import pricehikealert.InvalidPriceException;
import pricehikealert.NegotiationAssistant;
import pricehikealert.PermissionDeniedException;
import pricehikealert.Product;
import pricehikealert.ProfitAnalyzer;
import pricehikealert.PurchaseRecord;
import pricehikealert.ReportGenerator;
import pricehikealert.SaleRecord;
import pricehikealert.Store;
import pricehikealert.Supplier;
import pricehikealert.User;

/**
 * WebServer - the web version of the GUI. It uses Java's built-in HttpServer to
 * (1) send the web page files in the "web" folder, and
 * (2) answer the page's requests under /api/ by calling the back-end classes (Store, ProfitAnalyzer, ReportGenerator, NegotiationAssistant).
 * The page (JavaScript) only shows data and sends input; every rule and calculation is done here in Java.
 * Replies are JSON text built with String methods. Several requests run at once, but every
 * read or change of the shop's arrays happens inside synchronized (this), so two visitors can
 * never change them at the same moment. Only the slow AI call runs outside that lock.
 */
public class WebServer implements HttpHandler {

    private static final int MAX_SESSIONS = 500;
    private static final String WEB_FOLDER = "web";
    private static final String DEMO_FOLDER = "demo-data";

    private Store store;
    private ProfitAnalyzer analyzer;
    private ReportGenerator reports;
    private NegotiationAssistant assistant;

    // Logged-in visitors: token[i] belongs to sessionUser[i]. Oldest is replaced when full.
    private String[] sessionTokens = new String[MAX_SESSIONS];
    private User[] sessionUsers = new User[MAX_SESSIONS];
    private int sessionCount = 0;
    private int nextSessionSlot = 0;

    // Parameters of the request being handled (from the URL and the form body).
    private String[] paramNames = new String[0];
    private String[] paramValues = new String[0];

    public WebServer(Store store, ProfitAnalyzer analyzer, ReportGenerator reports, NegotiationAssistant assistant) {
        this.store = store;
        this.analyzer = analyzer;
        this.reports = reports;
        this.assistant = assistant;
    }

    /** Starts the web server. The port comes from the PORT environment variable (Render sets it) or 8080. */
    public static void main(String[] args) throws IOException {
        FileManager files = new FileManager("data");
        Store store = new Store(files);
        if (files.getSkippedLines() > 0) {
            System.out.println("Skipped " + files.getSkippedLines() + " broken or repeated line(s) in the data folder"
                    + " (a repeated ID throws DuplicateIdException, which is caught).");
        }
        ProfitAnalyzer analyzer = new ProfitAnalyzer(store);
        ReportGenerator reports = new ReportGenerator(store, analyzer, "reports");
        AIHelper ai = new AIHelper("config.txt");
        NegotiationAssistant assistant = new NegotiationAssistant(store, analyzer, ai, "ai_log.txt");

        int port = 8080;
        String portText = System.getenv("PORT");
        if (portText != null) {
            port = Integer.parseInt(portText.trim());
        }
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new WebServer(store, analyzer, reports, assistant));
        // Several requests at once, so one visitor waiting for the AI never freezes the others.
        // The shop data is still changed by one request at a time (see handle).
        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("PriceHikeAlert web version running at http://localhost:" + port
                + "  (AI key found: " + ai.hasKey() + ")");
        startKeepAwake(System.getenv("RENDER_EXTERNAL_URL"));
    }

    /**
     * The free Render plan puts the site to sleep after 15 minutes with no visitors,
     * and waking it shows a loading screen. Render gives the site's public address in
     * RENDER_EXTERNAL_URL, so the server visits itself every 10 minutes to stay awake.
     * Locally (NetBeans) that variable is missing, so nothing happens.
     */
    private static void startKeepAwake(final String siteUrl) {
        if (siteUrl == null || siteUrl.trim().isEmpty()) {
            return;
        }
        final long tenMinutes = 10L * 60 * 1000;
        java.util.Timer timer = new java.util.Timer(true); // true: never stops the app from closing
        timer.schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                try {
                    java.net.HttpURLConnection conn =
                            (java.net.HttpURLConnection) new java.net.URL(siteUrl.trim() + "/").openConnection();
                    conn.setRequestMethod("HEAD");
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(15000);
                    conn.getResponseCode();
                    conn.disconnect();
                } catch (IOException e) {
                    System.out.println("Keep-awake visit failed: " + e.getMessage());
                }
            }
        }, tenMinutes, tenMinutes);
        System.out.println("Keep-awake: visiting " + siteUrl + " every 10 minutes");
    }

    // ---------- every request starts here ----------

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.equals("/api/ai")) {
                sendJson(exchange, 200, handleAI(exchange));
            } else if (path.startsWith("/api/")) {
                String json;
                synchronized (this) { // one request at a time may read or change the shop's arrays
                    readParams(exchange);
                    json = handleApi(path.substring(5));
                }
                sendJson(exchange, 200, json);
            } else {
                sendFile(exchange, path);
            }
        } catch (InvalidInputException e) {
            sendError(exchange, 400, e);
        } catch (InvalidPriceException e) {
            sendError(exchange, 400, e);
        } catch (InsufficientStockException e) {
            sendError(exchange, 400, e);
        } catch (DuplicateIdException e) {
            sendError(exchange, 400, e);
        } catch (PermissionDeniedException e) {
            sendError(exchange, 403, e);
        } catch (Exception e) {
            // Anything unexpected becomes an error reply; the server itself keeps running.
            sendError(exchange, 500, e);
        }
    }

    /** Runs one API action and returns its JSON reply. */
    private String handleApi(String action) throws Exception {
        if (action.equals("login")) {
            return login();
        }
        User user = currentUser();
        if (action.equals("logout")) {
            return logout();
        }
        if (action.equals("state")) {
            return state(user);
        }
        if (action.equals("check")) {
            store.checkMenuAccess(user, readInt("item", "Menu item"));
            return "{\"ok\":true}";
        }
        if (action.equals("purchase")) {
            return purchase(user);
        }
        if (action.equals("sale")) {
            return sale(user);
        }
        if (action.equals("product")) {
            store.checkMenuAccess(user, 4);
            String id = store.createProduct(user, param("name"), readDouble("price", "Selling price"));
            return ok("Product " + id + " added with 0 stock.", false);
        }
        if (action.equals("supplier")) {
            store.checkMenuAccess(user, 5);
            String id = store.createSupplier(user, param("name"), param("contact"));
            return ok("Supplier " + id + " added.", false);
        }
        if (action.equals("price")) {
            store.checkMenuAccess(user, 6);
            double price = readDouble("price", "Selling price");
            store.changeSellingPrice(user, param("product"), price);
            return ok(String.format("%s now sells at RM%.2f.", store.getProduct(param("product")).getName(), price), false);
        }
        if (action.equals("settings")) {
            store.checkMenuAccess(user, 7);
            store.updateSettings(user, readDouble("target", "Target margin"), readDouble("threshold", "Alert threshold"));
            return ok("Settings saved.", false);
        }
        if (action.equals("report")) {
            store.checkMenuAccess(user, 9);
            String[][] rows = reports.getProfitRows();
            String rowsJson = "[";
            for (int i = 0; i < rows.length; i++) {
                rowsJson = rowsJson + (i > 0 ? "," : "") + stringArray(rows[i]);
            }
            return "{\"profit\":" + quote(reports.buildProfitReport()) + ",\"alerts\":" + quote(reports.buildAlertReport())
                    + ",\"rows\":" + rowsJson + "],\"below\":" + reports.countBelowTarget(rows) + "}";
        }
        if (action.equals("save-reports")) {
            store.checkMenuAccess(user, 9);
            return ok("Saved " + reports.saveProfitReport() + " and " + reports.saveAlertReport() + " on the server.", false);
        }
        if (action.equals("search")) {
            store.checkMenuAccess(user, 3);
            Product[] found = store.searchProducts(param("q"));
            String ids = "[";
            for (int i = 0; i < found.length; i++) {
                ids = ids + (i > 0 ? "," : "") + quote(found[i].getId());
            }
            return "{\"ids\":" + ids + "]}";
        }
        if (action.equals("simulate")) {
            return simulate(user);
        }
        if (action.equals("history")) {
            store.checkMenuAccess(user, 12);
            HistoryRecord[] history = store.getHistory(user);
            String json = "[";
            for (int i = 0; i < history.length; i++) {
                json = json + (i > 0 ? "," : "") + "{\"time\":" + quote(history[i].getTime())
                        + ",\"user\":" + quote(history[i].getUsername()) + ",\"action\":" + quote(history[i].getAction()) + "}";
            }
            return "{\"history\":" + json + "],\"records\":" + recentRecordsJson() + "}";
        }
        if (action.equals("cancel")) {
            boolean purchase = param("kind").equals("purchase");
            store.checkMenuAccess(user, purchase ? 1 : 2);
            int index = readInt("index", "Record");
            int quantity = readInt("quantity", "Quantity");
            if (purchase) {
                store.cancelPurchase(user, index, param("product"), param("supplier"), quantity, readDouble("cost", "Unit cost"));
            } else {
                store.cancelSale(user, index, param("product"), quantity, param("date"));
            }
            return ok("Cancelled. Stock is back to " + store.getProduct(param("product")).getStock() + ".", false);
        }
        if (action.equals("reset")) {
            store.resetToDemo(user, DEMO_FOLDER);
            return ok("Demo data loaded.", false);
        }
        if (action.equals("clear")) {
            store.clearAllData(user);
            return ok("All shop data cleared. Add your products and suppliers to start.", false);
        }
        if (action.equals("delete-product")) {
            store.checkMenuAccess(user, 4);
            String name = store.getProduct(param("product")).getName();
            store.deleteProduct(user, param("product"));
            return ok(name + " deleted.", false);
        }
        if (action.equals("delete-supplier")) {
            store.checkMenuAccess(user, 5);
            String name = store.getSupplier(param("supplier")).getName();
            store.deleteSupplier(user, param("supplier"));
            return ok(name + " deleted. Its old purchases stay in the cost history.", false);
        }
        throw new InvalidInputException("Unknown action: " + action);
    }

    // ---------- actions ----------

    private String login() throws InvalidInputException {
        User user = store.login(param("username"), param("password"));
        String token = UUID.randomUUID().toString();
        sessionTokens[nextSessionSlot] = token;
        sessionUsers[nextSessionSlot] = user;
        nextSessionSlot = (nextSessionSlot + 1) % MAX_SESSIONS;
        if (sessionCount < MAX_SESSIONS) {
            sessionCount++;
        }
        return "{\"token\":" + quote(token) + "}";
    }

    private String logout() {
        String token = param("token");
        for (int i = 0; i < sessionCount; i++) {
            if (token.equals(sessionTokens[i])) {
                sessionTokens[i] = null;
                sessionUsers[i] = null;
            }
        }
        return "{\"ok\":true}";
    }

    /** Returns the logged-in user for this request's token, or throws if not logged in. */
    private User currentUser() throws InvalidInputException {
        String token = param("token");
        for (int i = 0; i < sessionCount; i++) {
            if (token.length() > 0 && token.equals(sessionTokens[i])) {
                return sessionUsers[i];
            }
        }
        throw new InvalidInputException("Please log in again.");
    }

    /** Everything the page needs to draw itself. Owner-only data is only sent to the Owner. */
    /** The newest purchases and sales (up to 5 of each, newest first), for the Owner's Cancel buttons on the History page. */
    private String recentRecordsJson() {
        String json = "[";
        int[] purchases = newestByDate(purchaseDates());
        for (int k = 0; k < purchases.length; k++) {
            int i = purchases[k];
            PurchaseRecord r = store.getPurchases()[i];
            json = json + (k > 0 ? "," : "") + purchaseJson(i).replace("}",
                    ",\"text\":" + quote(String.format("%s: %d x %s from %s at RM%.2f", r.getDate(), r.getQuantity(),
                            productName(r.getProductId()), supplierName(r.getSupplierId()), r.getUnitCost())) + "}");
        }
        int[] sales = newestByDate(saleDates());
        for (int k = 0; k < sales.length; k++) {
            int i = sales[k];
            SaleRecord r = store.getSales()[i];
            json = json + (purchases.length + k > 0 ? "," : "") + saleJson(i).replace("}",
                    ",\"text\":" + quote(String.format("%s: %d x %s at RM%.2f", r.getDate(), r.getQuantity(),
                            productName(r.getProductId()), r.getUnitPrice())) + "}");
        }
        return json + "]";
    }

    private String[] purchaseDates() {
        String[] dates = new String[store.getPurchaseCount()];
        for (int i = 0; i < dates.length; i++) {
            dates[i] = store.getPurchases()[i].getDate();
        }
        return dates;
    }

    private String[] saleDates() {
        String[] dates = new String[store.getSaleCount()];
        for (int i = 0; i < dates.length; i++) {
            dates[i] = store.getSales()[i].getDate();
        }
        return dates;
    }

    /**
     * Positions of the 5 newest records by date (yyyy-mm-dd sorts as text), newest first; on the same date the
     * one entered later comes first. Records are not stored in date order, so the file position is not enough.
     * The positions are kept because Cancel sends them back.
     */
    static int[] newestByDate(String[] dates) {
        int[] order = new int[dates.length];
        for (int i = 0; i < order.length; i++) {
            order[i] = order.length - 1 - i;   // entered last first, so equal dates keep that order
        }
        for (int i = 1; i < order.length; i++) {   // insertion sort, newest date first (stable)
            int pos = order[i];
            int j = i - 1;
            while (j >= 0 && dates[order[j]].compareTo(dates[pos]) < 0) {
                order[j + 1] = order[j];
                j--;
            }
            order[j + 1] = pos;
        }
        int[] top = new int[Math.min(5, order.length)];
        for (int i = 0; i < top.length; i++) {
            top[i] = order[i];
        }
        return top;
    }

    private String supplierName(String supplierId) {
        try {
            return store.getSupplier(supplierId).getName();
        } catch (InvalidInputException e) {
            return supplierId;
        }
    }

    private String productName(String productId) {
        try {
            return store.getProduct(productId).getName();
        } catch (InvalidInputException e) {
            return productId;
        }
    }

    private String state(User user) {
        boolean owner = user.canManagePricing();
        String json = "{\"user\":{\"name\":" + quote(user.getUsername()) + ",\"role\":" + quote(user.getRole())
                + ",\"owner\":" + owner + "}";
        json = json + ",\"menu\":" + stringArray(User.getAllMenuItems()) + ",\"allowed\":" + user.getMenuOptions().length;
        json = json + ",\"languages\":" + stringArray(NegotiationAssistant.LANGUAGES);

        json = json + ",\"products\":[";
        for (int i = 0; i < store.getProductCount(); i++) {
            Product p = store.getProducts()[i];
            json = json + (i > 0 ? "," : "") + "{\"id\":" + quote(p.getId()) + ",\"name\":" + quote(p.getName())
                    + ",\"price\":" + quote(String.format("%.2f", p.getSellingPrice())) + ",\"stock\":" + p.getStock()
                    + ",\"low\":" + analyzer.isLowStock(p) + ",\"lastPaid\":" + quote(analyzer.getLastPaidText(p.getId()));
            if (owner) {
                String cost = "-";
                String margin = "-";
                try {
                    if (analyzer.hasPurchases(p.getId())) {
                        cost = String.format("%.2f", analyzer.getLatestCost(p.getId()));
                        margin = String.format("%.1f%%", analyzer.getMarginPercent(p));
                    }
                } catch (InvalidInputException e) {
                    margin = "-";
                }
                json = json + ",\"cost\":" + quote(cost) + ",\"margin\":" + quote(margin)
                        + ",\"status\":" + quote(analyzer.getStatus(p)) + ",\"below\":" + isBelow(p);
                if (isBelow(p)) {
                    json = json + ",\"gap\":" + quote(String.format("%.1f", marginGap(p)))
                            + ",\"fix\":" + quote(fixPrice(p));
                }
            }
            json = json + "}";
        }
        json = json + "]";

        json = json + ",\"suppliers\":[";
        for (int i = 0; i < store.getSupplierCount(); i++) {
            Supplier s = store.getSuppliers()[i];
            json = json + (i > 0 ? "," : "") + "{\"id\":" + quote(s.getId()) + ",\"name\":" + quote(s.getName()) + "}";
        }
        json = json + "]";

        json = json + ",\"dashboard\":{\"products\":" + store.getProductCount()
                + ",\"totalStock\":" + analyzer.getTotalStock() + ",\"lowStock\":" + analyzer.countLowStock()
                + ",\"lowLevel\":" + ProfitAnalyzer.LOW_STOCK_LEVEL;
        if (owner) {
            json = json + ",\"extraCost\":" + quote(String.format("RM%.2f", analyzer.getTotalExtraCost()))
                    + ",\"alerts\":" + analyzer.getAllAlerts().length
                    + ",\"belowTarget\":" + analyzer.countBelowTarget();
        }
        json = json + "}";

        if (owner) {
            json = json + ",\"settings\":{\"target\":" + quote("" + store.getTargetMarginPercent())
                    + ",\"threshold\":" + quote("" + store.getAlertThresholdPercent()) + "}";
            json = json + ",\"alerts\":" + alertsJson();
            json = json + ",\"belowOrder\":" + belowOrderJson();
            json = json + ",\"nextProductId\":" + quote(store.nextProductId()) + ",\"nextSupplierId\":" + quote(store.nextSupplierId());
        }
        return json + "}";
    }

    /** Percentage points between the target margin and this product's margin (0 if unknown). */
    private double marginGap(Product p) {
        try {
            return store.getTargetMarginPercent() - analyzer.getMarginPercent(p);
        } catch (InvalidInputException e) {
            return 0;
        }
    }

    /** The selling price that would bring this product back to the target margin, like "RM25.00". */
    private String fixPrice(Product p) {
        try {
            return String.format("RM%.2f", analyzer.suggestPrice(analyzer.getLatestCost(p.getId()), store.getTargetMarginPercent()));
        } catch (InvalidPriceException e) {
            return "-";
        }
    }

    /** IDs of the products below the target margin, the furthest below first (selection sort). */
    private String belowOrderJson() {
        Product[] below = new Product[store.getProductCount()];
        int count = 0;
        for (int i = 0; i < store.getProductCount(); i++) {
            if (isBelow(store.getProducts()[i])) {
                below[count] = store.getProducts()[i];
                count++;
            }
        }
        for (int i = 0; i < count - 1; i++) {
            int worst = i;
            for (int j = i + 1; j < count; j++) {
                if (marginGap(below[j]) > marginGap(below[worst])) {
                    worst = j;
                }
            }
            Product swap = below[i];
            below[i] = below[worst];
            below[worst] = swap;
        }
        String json = "[";
        for (int i = 0; i < count; i++) {
            json = json + (i > 0 ? "," : "") + quote(below[i].getId());
        }
        return json + "]";
    }

    /** True if this product sells below the target margin; false if it has no purchase yet. */
    private boolean isBelow(Product p) {
        try {
            return analyzer.hasPurchases(p.getId()) && analyzer.isBelowTarget(p);
        } catch (InvalidInputException e) {
            return false;
        }
    }

    private String alertsJson() {
        CostAlert[] alerts = analyzer.getAllAlerts();
        String json = "[";
        for (int i = 0; i < alerts.length; i++) {
            CostAlert a = alerts[i];
            String margin;
            try {
                margin = String.format("%.1f%%", analyzer.getMarginPercent(a.getProduct()));
            } catch (InvalidInputException e) {
                margin = "-";
            }
            String cheapest = "-";
            PurchaseRecord best = analyzer.getCheapestLatestPrice(a.getProduct().getId());
            if (best != null) {
                Supplier s = store.findSupplier(best.getSupplierId());
                cheapest = String.format("RM%.2f from %s", best.getUnitCost(), (s == null) ? best.getSupplierId() : s.getName());
            }
            PurchaseRecord latest = analyzer.getLatestPurchase(a.getProduct().getId());
            Supplier latestSupplier = (latest == null) ? null : store.findSupplier(latest.getSupplierId());
            double[] trend = analyzer.getRecentCosts(a.getProduct().getId(), 6);
            String trendJson = "[";
            for (int t = 0; t < trend.length; t++) {
                trendJson = trendJson + (t > 0 ? "," : "") + String.format(java.util.Locale.ROOT, "%.2f", trend[t]);
            }
            trendJson = trendJson + "]";
            json = json + (i > 0 ? "," : "") + "{\"id\":" + quote(a.getProduct().getId())
                    + ",\"extra\":" + quote(String.format("RM%.2f", analyzer.getExtraCost(a)))
                    + ",\"supplier\":" + quote(latestSupplier == null ? "-" : latestSupplier.getName())
                    + ",\"date\":" + quote(latest == null ? "-" : latest.getDate())
                    + ",\"qty\":" + (latest == null ? 0 : latest.getQuantity())
                    + ",\"trend\":" + trendJson
                    + ",\"product\":" + quote(a.getProduct().getName())
                    + ",\"before\":" + quote(String.format("RM%.2f", a.getPreviousAverageCost()))
                    + ",\"latest\":" + quote(String.format("RM%.2f", a.getLatestCost()))
                    + ",\"rise\":" + quote(String.format("+%.1f%%", a.getIncreasePercent()))
                    + ",\"margin\":" + quote(margin) + ",\"cheapest\":" + quote(cheapest) + "}";
        }
        return json + "]";
    }

    private String purchase(User user) throws Exception {
        store.checkMenuAccess(user, 1);
        String productId = param("product");
        store.recordPurchase(user, productId, param("supplier"), readInt("quantity", "Quantity"), readDouble("cost", "Unit cost"));
        Product product = store.getProduct(productId);
        CostAlert alert = analyzer.checkForAlert(product);
        String undo = purchaseJson(store.getPurchaseCount() - 1);
        if (alert != null && user.canManagePricing()) { // only the Owner is told about price hikes
            return withUndo(ok(String.format("Saved. %s cost is up %.1f%% (RM%.2f -> RM%.2f).", product.getName(),
                    alert.getIncreasePercent(), alert.getPreviousAverageCost(), alert.getLatestCost()), true), undo);
        }
        return withUndo(ok("Saved. " + product.getName() + " stock is now " + product.getStock() + ".", false), undo);
    }

    private String sale(User user) throws Exception {
        store.checkMenuAccess(user, 2);
        SaleRecord sale = store.recordSale(user, param("product"), readInt("quantity", "Quantity"));
        Product product = store.getProduct(param("product"));
        return withUndo(ok(String.format("Saved: %d x RM%.2f = RM%.2f. %s stock left: %d.", sale.getQuantity(), sale.getUnitPrice(),
                sale.getTotal(), product.getName(), product.getStock()), false),
                saleJson(store.getSaleCount() - 1));
    }

    private String simulate(User user) throws Exception {
        store.checkMenuAccess(user, 10);
        Product p = store.getProduct(param("product"));
        if (!analyzer.hasPurchases(p.getId())) {
            throw new InvalidInputException(p.getName() + " has no purchase yet, so its cost is unknown.");
        }
        double cost = analyzer.getLatestCost(p.getId());
        double target = readDouble("target", "Target margin");
        double price = analyzer.suggestPrice(cost, target);
        String reply = ok(String.format("Cost RM%.2f, now RM%.2f (margin %.1f%%). For %.1f%% margin, sell at RM%.2f (RM%+.2f).",
                cost, p.getSellingPrice(), analyzer.getMarginPercent(p), target, price, price - p.getSellingPrice()), false);
        // the exact price, so the page's "Apply this price" button can send it to the normal price change
        return reply.substring(0, reply.length() - 1) + ",\"apply\":{\"product\":" + quote(p.getId())
                + ",\"price\":" + quote(String.format("%.2f", price)) + "}}";
    }

    /**
     * The AI feature. The shop data is read inside the lock, but the slow call to the AI
     * (several seconds) happens outside it, so other visitors are not kept waiting.
     * If the AI is unavailable, the fallback is a normal reply, not an error.
     */
    private String handleAI(HttpExchange exchange) throws Exception {
        CostAlert chosen = null;
        User user;
        int language;
        String prompt;
        synchronized (this) {
            readParams(exchange);
            user = currentUser();
            store.checkMenuAccess(user, 11);
            // Found by product ID, not list position: visitors share one shop, so the list can change.
            CostAlert[] alerts = analyzer.getAllAlerts();
            for (int i = 0; i < alerts.length; i++) {
                if (alerts[i].getProduct().getId().equalsIgnoreCase(param("product"))) {
                    chosen = alerts[i];
                }
            }
            if (chosen == null) {
                throw new InvalidInputException("This product has no price-hike alert any more. Refresh the page.");
            }
            language = readInt("language", "Language");
            prompt = assistant.buildPrompt(chosen, language);
        }
        try {
            // shortcut: the hourly AI limit counter is not locked, so two calls at the same instant
            // could both pass the last free slot; fine for a demo, lock it if the limit must be exact.
            String reply = assistant.send(prompt);
            synchronized (this) {
                String[] parts = assistant.finishReply(chosen, language, user, reply);
                return "{\"ok\":true,\"explain\":" + quote(parts[0]) + ",\"message\":" + quote(parts[1]) + "}";
            }
        } catch (AIServiceException e) {
            // AI is off or failed: send a ready-made message instead, so the owner still has something to copy
            String template = "";
            try {
                template = assistant.buildTemplateMessage(chosen, language);
            } catch (InvalidInputException ignored) {
                template = ""; // language already checked by buildPrompt, kept for safety
            }
            return "{\"ok\":false,\"reason\":" + quote(e.getMessage()) + ",\"message\":" + quote(template) + "}";
        }
    }

    // ---------- reading the request ----------

    /** Reads name=value pairs from the URL query and the form body into the two param arrays. */
    private void readParams(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getRawQuery();
        String body = readAll(exchange.getRequestBody());
        String all = "";
        if (query != null) {
            all = query;
        }
        if (body.length() > 0) {
            all = (all.length() > 0) ? all + "&" + body : body;
        }
        String[] pairs = (all.length() == 0) ? new String[0] : all.split("&");
        paramNames = new String[pairs.length];
        paramValues = new String[pairs.length];
        for (int i = 0; i < pairs.length; i++) {
            int equalsAt = pairs[i].indexOf("=");
            String name = (equalsAt < 0) ? pairs[i] : pairs[i].substring(0, equalsAt);
            String value = (equalsAt < 0) ? "" : pairs[i].substring(equalsAt + 1);
            paramNames[i] = URLDecoder.decode(name, "UTF-8");
            paramValues[i] = URLDecoder.decode(value, "UTF-8");
        }
    }

    /** Returns the value of a request parameter, or "" if it was not sent. */
    private String param(String name) {
        for (int i = 0; i < paramNames.length; i++) {
            if (paramNames[i].equals(name)) {
                return paramValues[i];
            }
        }
        return "";
    }

    private int readInt(String name, String label) throws InvalidInputException {
        return Store.parseWholeNumber(label, param(name));
    }

    private double readDouble(String name, String label) throws InvalidInputException {
        return Store.parseDecimal(label, param(name));
    }

    private static String readAll(InputStream stream) {
        Scanner reader = new Scanner(stream, "UTF-8");
        String text = "";
        while (reader.hasNextLine()) {
            text = text + reader.nextLine();
        }
        reader.close();
        return text;
    }

    // ---------- writing the reply ----------

    private static String quote(String text) {
        return "\"" + AIHelper.escapeJson(text) + "\"";
    }

    private static String stringArray(String[] items) {
        String json = "[";
        for (int i = 0; i < items.length; i++) {
            json = json + (i > 0 ? "," : "") + quote(items[i]);
        }
        return json + "]";
    }

    /**
     * What the page sends back to cancel a purchase: its position plus product, supplier, quantity and cost,
     * so Java can check the record at that position is still the same one.
     */
    private String purchaseJson(int index) {
        PurchaseRecord r = store.getPurchases()[index];
        return "{\"kind\":\"purchase\",\"index\":" + index + ",\"product\":" + quote(r.getProductId())
                + ",\"supplier\":" + quote(r.getSupplierId()) + ",\"quantity\":" + r.getQuantity()
                + ",\"cost\":" + quote(String.format("%.2f", r.getUnitCost())) + "}";
    }

    /** Same for a sale: position, product, quantity and date. */
    private String saleJson(int index) {
        SaleRecord r = store.getSales()[index];
        return "{\"kind\":\"sale\",\"index\":" + index + ",\"product\":" + quote(r.getProductId())
                + ",\"quantity\":" + r.getQuantity() + ",\"date\":" + quote(r.getDate()) + "}";
    }

    /** Adds the undo details to an ok(...) reply, so the page can offer an Undo button. */
    private static String withUndo(String okJson, String undo) {
        return okJson.substring(0, okJson.length() - 1) + ",\"undo\":" + undo + "}";
    }

    private static String ok(String message, boolean warning) {
        return "{\"ok\":true,\"warning\":" + warning + ",\"message\":" + quote(message) + "}";
    }

    /** Sends a caught exception as {"error": "ExceptionName", "message": "..."}. */
    private void sendError(HttpExchange exchange, int status, Exception e) throws IOException {
        String message = (e.getMessage() == null) ? "Something went wrong." : e.getMessage();
        sendJson(exchange, status, "{\"error\":" + quote(e.getClass().getSimpleName()) + ",\"message\":" + quote(message) + "}");
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        send(exchange, status, "application/json; charset=utf-8", json.getBytes("UTF-8"));
    }

    /** Sends a file from the web folder. "/" means index.html. Paths with ".." are refused. */
    private void sendFile(HttpExchange exchange, String path) throws IOException {
        if (path.equals("/")) {
            path = "/index.html";
        }
        File file = new File(WEB_FOLDER, path.substring(1));
        if (path.indexOf("..") >= 0 || !file.isFile()) {
            send(exchange, 404, "text/plain; charset=utf-8", "Not found".getBytes("UTF-8"));
            return;
        }
        String type = "text/plain; charset=utf-8";
        if (path.endsWith(".html")) {
            type = "text/html; charset=utf-8";
        } else if (path.endsWith(".css")) {
            type = "text/css; charset=utf-8";
        } else if (path.endsWith(".js")) {
            type = "application/javascript; charset=utf-8";
        } else if (path.endsWith(".svg")) {
            type = "image/svg+xml";
        } else if (path.endsWith(".png")) {
            type = "image/png";
        } else if (path.endsWith(".woff2")) {
            type = "font/woff2";
        }
        byte[] bytes = new byte[(int) file.length()];
        FileInputStream in = new FileInputStream(file);
        int read = 0;
        while (read < bytes.length) {
            int n = in.read(bytes, read, bytes.length - read);
            if (n < 0) {
                break;
            }
            read = read + n;
        }
        in.close();
        send(exchange, 200, type, bytes);
    }

    private void send(HttpExchange exchange, int status, String type, byte[] bytes) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream out = exchange.getResponseBody();
        out.write(bytes);
        out.close();
    }
}
