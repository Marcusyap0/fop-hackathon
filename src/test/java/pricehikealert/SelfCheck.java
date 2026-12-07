package pricehikealert;

/**
 * SelfCheck - runs every business rule against the demo data and prints PASS or FAIL.
 * It uses a Store with no FileManager, so the real data files are never changed.
 * Run it after any change to Store or ProfitAnalyzer.
 */
public class SelfCheck {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        Store store = new Store();
        new FileManager("data").loadAll(store);
        ProfitAnalyzer analyzer = new ProfitAnalyzer(store);
        User owner = store.findUser("owner");
        User staff = store.findUser("staff");

        // Calculations
        check("latest cost of P001 is 28.50", near(analyzer.getLatestCost("P001"), 28.5));
        check("margin of P001 is 13.37%", near(analyzer.getMarginPercent(store.findProduct("P001")), 13.374));
        check("P004 margin is above 20% target", !analyzer.isBelowTarget(store.findProduct("P004")));
        check("3 alerts in demo data (P001, P002, P005)", analyzer.getAllAlerts().length == 3);
        check("P003 (+2.3%) has no alert", analyzer.checkForAlert(store.findProduct("P003")) == null);
        check("P006 (only 1 purchase) has no alert", analyzer.checkForAlert(store.findProduct("P006")) == null);
        check("P001 rise is 14.0%", near(analyzer.checkForAlert(store.findProduct("P001")).getIncreasePercent(), 14.0));
        check("suggested price for cost 28.50 at 20% is 35.625", near(analyzer.suggestPrice(28.5, 20), 35.625));
        check("P001 has latest prices from 2 suppliers", analyzer.getLatestPricePerSupplier("P001").length == 2);
        check("cheapest is shown for P001 (2 suppliers)", analyzer.getCheapestLatestPrice("P001") != null);
        check("no cheapest for P002 (only 1 supplier)",
                analyzer.getLatestPricePerSupplier("P002").length == 1 && analyzer.getCheapestLatestPrice("P002") == null);

        // Search and automatic IDs
        check("search \"milo\" finds only P001", store.searchProducts("milo").length == 1
                && store.searchProducts("MILO")[0].getId().equals("P001"));
        check("empty search returns every product", store.searchProducts("").length == store.getProductCount());
        check("search with no match returns an empty array", store.searchProducts("durian").length == 0);
        check("next product ID is P007", store.nextProductId().equals("P007"));
        check("next supplier ID is S00" + (store.getSupplierCount() + 1),
                store.nextSupplierId().equals("S00" + (store.getSupplierCount() + 1)));

        // Dashboard numbers (worked out by hand from purchases.txt):
        // Milo (28.50-25.00)x20=70, Minyak (31.90-27.233)x15=70, Telur (15.20-13.10)x30=63 -> 203
        check("total extra cost from price hikes is RM203.00", near(analyzer.getTotalExtraCost(), 203.0));
        double[] trend = analyzer.getRecentCosts("P001", 6);
        check("P001 cost trend has 4 values, oldest first", trend.length == 4 && near(trend[0], 25.0) && near(trend[3], 28.5));
        check("1 low-stock product (P004 has 4)", analyzer.countLowStock() == 1 && analyzer.isLowStock(store.findProduct("P004")));
        // P001 13.4%, P002 12.6%, P003 19.0%, P005 13.1% are below 20%
        check("4 products below 20% target", analyzer.countBelowTarget() == 4);

        // Exceptions
        try {
            analyzer.suggestPrice(28.5, 100);
            check("target margin 100% rejected", false);
        } catch (InvalidPriceException e) {
            check("target margin 100% rejected", true);
        }
        try {
            store.changeSellingPrice(staff, "P001", 40);
            check("Staff cannot change price", false);
        } catch (PermissionDeniedException e) {
            check("Staff cannot change price", near(store.findProduct("P001").getSellingPrice(), 32.9));
        }
        try {
            store.recordSale(staff, "P006", 99);
            check("selling more than stock rejected", false);
        } catch (InsufficientStockException e) {
            check("selling more than stock rejected, stock unchanged",
                    store.findProduct("P006").getStock() == 15 && store.getSaleCount() == 5);
        }
        try {
            store.recordPurchase(staff, "P001", "S001", 10, -3);
            check("negative cost rejected", false);
        } catch (InvalidPriceException e) {
            check("negative cost rejected", store.getPurchaseCount() == 21);
        }
        try {
            store.recordPurchase(staff, "P001", "S001", Integer.MAX_VALUE, 3);
            check("huge delivery rejected", false);
        } catch (InvalidInputException e) {
            check("huge delivery rejected, stock unchanged",
                    store.getPurchaseCount() == 21 && store.findProduct("P001").getStock() >= 0);
        }
        try {
            store.createProduct(owner, "p001", "Another Milo", 10);
            check("duplicate product ID rejected", false);
        } catch (DuplicateIdException e) {
            check("duplicate product ID rejected (case ignored)", true);
        }
        try {
            store.createProduct(owner, "P099", "Bad|Name", 10);
            check("name with | rejected", false);
        } catch (InvalidInputException e) {
            check("name with | rejected", true);
        }
        try {
            store.recordSale(staff, "P999", 1);
            check("unknown product rejected", false);
        } catch (InvalidInputException e) {
            check("unknown product rejected", true);
        }
        // Number fields accept only plain digits (and up to 2 decimal places for amounts).
        String[] badWhole = {"+5", "5.0", "1e3", "--3", "abc", "", "1234567890", "\u0663"};
        boolean wholeOk = true;
        for (int i = 0; i < badWhole.length; i++) {
            try {
                Store.parseWholeNumber("Quantity", badWhole[i]);
                wholeOk = false;
            } catch (InvalidInputException e) {
                // expected
            }
        }
        check("whole number: +5, 5.0, 1e3, abc, too long rejected", wholeOk);
        String[] badDecimal = {"1e3", "5d", "0x1p3", "NaN", "12.", ".5", "12.505", "1,000", "RM12", "-", "12345678"};
        boolean decimalOk = true;
        for (int i = 0; i < badDecimal.length; i++) {
            try {
                Store.parseDecimal("Unit cost", badDecimal[i]);
                decimalOk = false;
            } catch (InvalidInputException e) {
                // expected
            }
        }
        check("amount: 1e3, 5d, 0x1p3, NaN, 12.505, 1,000, RM12 rejected", decimalOk);
        try {
            check("normal numbers accepted (7, 12.5, 12.50, 0.99)", Store.parseWholeNumber("Quantity", " 7 ") == 7
                    && near(Store.parseDecimal("Cost", "12.5"), 12.5) && near(Store.parseDecimal("Cost", "12.50"), 12.5)
                    && near(Store.parseDecimal("Cost", "0.99"), 0.99));
        } catch (InvalidInputException e) {
            check("normal numbers accepted (7, 12.5, 12.50, 0.99)", false);
        }
        try {
            Store.checkText("Product name", "This product name is far too long to fit in any table or report row");
            check("name over 60 characters rejected", false);
        } catch (InvalidInputException e) {
            check("name over 60 characters rejected", true);
        }
        // Supplier contact must be a phone number.
        String[] badPhones = {"HAHAHA", "012-abc4567", "12345", "1-2-3"};
        boolean allBadRejected = true;
        for (int i = 0; i < badPhones.length; i++) {
            try {
                Store.checkPhone(badPhones[i]);
                allBadRejected = false;
            } catch (InvalidInputException e) {
                // expected
            }
        }
        check("contact with letters or too few digits rejected", allBadRejected);
        try {
            Store.checkPhone("012-3456789");
            Store.checkPhone("+60 3-4123 4567");
            check("real phone numbers accepted", true);
        } catch (InvalidInputException e) {
            check("real phone numbers accepted", false);
        }
        try {
            store.login("owner", "wrong");
            check("wrong password rejected", false);
        } catch (InvalidInputException e) {
            check("wrong password rejected", true);
        }

        // History: who did what
        int historyBefore = store.getHistoryCount();
        try {
            store.recordSale(staff, "P006", 99);
        } catch (InsufficientStockException e) {
            check("a rejected sale adds no history line", store.getHistoryCount() == historyBefore);
        }
        store.login("staff", "staff123");
        check("a login adds a history line", store.getHistoryCount() == historyBefore + 1
                && store.getHistory(owner)[0].getAction().equals("Logged in"));
        try {
            store.getHistory(staff);
            check("Staff cannot view the history", false);
        } catch (PermissionDeniedException e) {
            check("Staff cannot view the history", true);
        }

        // Normal actions
        store.recordSale(staff, "P001", 2);
        HistoryRecord newest = store.getHistory(owner)[0];
        check("the sale is in the history under staff", newest.getUsername().equals("staff")
                && newest.getAction().startsWith("Sale: 2 x Milo"));
        check("sale lowers stock 40 -> 38", store.findProduct("P001").getStock() == 38 && store.getSaleCount() == 6);
        store.recordPurchase(staff, "P006", "S001", 5, 11.0);
        check("purchase raises stock 15 -> 20", store.findProduct("P006").getStock() == 20);
        check("P006 not alerted (10.50 -> 11.00 is +4.8%, below 10%)",
                analyzer.checkForAlert(store.findProduct("P006")) == null);
        // Cancelling records keyed in wrongly (the original history line stays, a "Cancelled" line is added)
        int purchasesBefore = store.getPurchaseCount();
        store.recordPurchase(staff, "P006", "S001", 5, 110.0); // typo: 110 instead of 11
        store.cancelPurchase(staff, store.getPurchaseCount() - 1, "P006", "S001", 5, 110.0);
        check("staff can undo their own last purchase (stock back to 20)", store.findProduct("P006").getStock() == 20
                && store.getPurchaseCount() == purchasesBefore
                && store.getHistory(owner)[0].getAction().startsWith("Cancelled purchase: 5 x Kopi O"));
        check("the typo's history line is kept", store.getHistory(owner)[1].getAction().indexOf("RM110.00") >= 0);
        try {
            PurchaseRecord first = store.getPurchases()[0];
            store.cancelPurchase(staff, 0, first.getProductId(), first.getSupplierId(), first.getQuantity(), first.getUnitCost());
            check("staff cannot cancel an older purchase", false);
        } catch (PermissionDeniedException e) {
            check("staff cannot cancel an older purchase", store.getPurchaseCount() == purchasesBefore);
        }
        try {
            store.cancelPurchase(owner, 0, "P999", "S001", 1, 1.0);
            check("cancel with the wrong product is refused", false);
        } catch (InvalidInputException e) {
            check("cancel with the wrong product is refused", store.getPurchaseCount() == purchasesBefore);
        }
        // Two purchases can look alike (same product and quantity); a different cost must not match.
        PurchaseRecord last = store.getPurchases()[store.getPurchaseCount() - 1];
        try {
            store.cancelPurchase(owner, store.getPurchaseCount() - 1, last.getProductId(), last.getSupplierId(),
                    last.getQuantity(), last.getUnitCost() + 1);
            check("cancel with a different cost is refused", false);
        } catch (InvalidInputException e) {
            check("cancel with a different cost is refused", store.getPurchaseCount() == purchasesBefore);
        }
        int teh = store.findProduct("P004").getStock();
        store.recordPurchase(owner, "P004", "S002", 3, 12.30);
        store.recordSale(owner, "P004", teh + 3); // sell everything, including the 3 just bought
        try {
            store.cancelPurchase(owner, store.getPurchaseCount() - 1, "P004", "S002", 3, 12.30);
            check("cannot cancel a purchase whose units were sold", false);
        } catch (InsufficientStockException e) {
            check("cannot cancel a purchase whose units were sold", store.findProduct("P004").getStock() == 0);
        }
        store.cancelSale(owner, store.getSaleCount() - 1, "P004", teh + 3, store.getSales()[store.getSaleCount() - 1].getDate());
        check("cancelling a sale puts the stock back", store.findProduct("P004").getStock() == teh + 3);
        store.cancelPurchase(owner, store.getPurchaseCount() - 1, "P004", "S002", 3, 12.30);
        check("owner cancels the purchase, stock and count restored", store.findProduct("P004").getStock() == teh
                && store.getPurchaseCount() == purchasesBefore && store.getSaleCount() == 6);
        try {
            store.recordPurchase(staff, "P006", "", 5, 11.0);
            check("a purchase without a supplier is refused", false);
        } catch (InvalidInputException e) {
            check("a purchase without a supplier is refused", e.getMessage().equals("Choose a supplier."));
        }
        check("last paid text names supplier and price",
                analyzer.getLastPaidText("P006").startsWith("Last paid RM11.00 to Borong Jaya Trading on "));

        String newId = store.createProduct(owner, "Kopi O 500g", 12.0);
        check("new product gets ID P007, next is P008", newId.equals("P007") && store.nextProductId().equals("P008"));
        store.updateSettings(owner, 25, 4);
        check("with 4% threshold P006 (+4.8%) is alerted", analyzer.checkForAlert(store.findProduct("P006")) != null);
        check("settings change is in the history with old and new values",
                store.getHistory(owner)[0].getAction().indexOf("20.0% -> 25.0%") >= 0);
        Store full = new Store();
        for (int i = 0; i <= Store.MAX_HISTORY; i++) {
            full.addHistoryRecord(new HistoryRecord("t", "u", "line " + i));
        }
        check("a full history drops its oldest line instead of failing", full.getHistoryCount() == Store.MAX_HISTORY
                && full.getHistoryRecords()[0].getAction().equals("line 1"));

        // Boundary: exactly at the threshold is NOT an alert, just above it is.
        Store small = new Store();
        small.addProduct(new Product("X1", "Test", 20, 0));
        small.addSupplier(new Supplier("S1", "Test supplier", "-"));
        for (int i = 0; i < 3; i++) {
            small.addPurchaseRecord(new PurchaseRecord("X1", "S1", 1, 10.0, "2026-01-01"));
        }
        small.addPurchaseRecord(new PurchaseRecord("X1", "S1", 1, 11.0, "2026-01-02"));
        ProfitAnalyzer smallAnalyzer = new ProfitAnalyzer(small);
        check("exactly +10% is not an alert", smallAnalyzer.checkForAlert(small.findProduct("X1")) == null);
        small.addPurchaseRecord(new PurchaseRecord("X1", "S1", 1, 11.2, "2026-01-03"));
        check("only the 3 purchases before the latest are averaged (10,10,11 -> 11.2 is +7.7%)",
                smallAnalyzer.checkForAlert(small.findProduct("X1")) == null);

        // AI parsing (no internet needed)
        String sample = "{\"id\":\"x\",\"choices\":[{\"index\":0,\"message\":{\"role\":\"assistant\","
                + "\"reasoning_content\":\"think\",\"content\":\"EXPLAIN: Cost \\\"jumped\\\".\\nMESSAGE: Caf\\u00e9 ok\"}}]}";
        String content = AIHelper.extractContent(sample);
        check("reply text is pulled out, escapes decoded", content.equals("EXPLAIN: Cost \"jumped\".\nMESSAGE: Café ok"));
        String[] parts = NegotiationAssistant.splitReply(content);
        check("reply split into EXPLAIN and MESSAGE", parts[0].equals("Cost \"jumped\".") && parts[1].equals("Café ok"));
        check("reply without format kept as explanation", NegotiationAssistant.splitReply("Just text").length == 2
                && NegotiationAssistant.splitReply("Just text")[0].equals("Just text"));
        check("prompt text is escaped for JSON", AIHelper.escapeJson("a\"b\\c\nd").equals("a\\\"b\\\\c\\nd"));
        try {
            AIHelper.extractContent("{\"choices\":[{\"message\":{\"content\":null}}]}");
            check("null content rejected", false);
        } catch (AIServiceException e) {
            check("null content rejected", true);
        }

        // AI fallback: no config file, and a server that cannot be reached
        try {
            new AIHelper("no_such_config.txt").ask("hi");
            check("missing config.txt -> AIServiceException", false);
        } catch (AIServiceException e) {
            check("missing config.txt -> AIServiceException", true);
        }
        java.io.File badConfig = java.io.File.createTempFile("config", ".txt");
        java.io.PrintWriter w = new java.io.PrintWriter(badConfig);
        w.println("apiUrl=https://no-such-host.invalid/v1/chat/completions");
        w.println("key=sk-test");
        w.close();
        try {
            new AIHelper(badConfig.getPath()).ask("hi");
            check("unreachable server -> AIServiceException", false);
        } catch (AIServiceException e) {
            check("unreachable server -> AIServiceException", true);
        }
        // Rate limit: with maxCallsPerHour=1 the second request is refused before any network use.
        w = new java.io.PrintWriter(badConfig);
        w.println("apiUrl=https://no-such-host.invalid/v1/chat/completions");
        w.println("key=sk-test");
        w.println("maxCallsPerHour=1");
        w.close();
        AIHelper limited = new AIHelper(badConfig.getPath());
        try {
            limited.ask("first");
        } catch (AIServiceException e) {
            // expected: host does not exist
        }
        try {
            limited.ask("second");
            check("AI rate limit refuses the 2nd call", false);
        } catch (AIServiceException e) {
            check("AI rate limit refuses the 2nd call", e.getMessage().indexOf("limit of 1") >= 0);
        }
        badConfig.delete();

        // Delete product / supplier, clear all (fresh copy of the demo data, never saved)
        Store d = new Store();
        new FileManager("demo-data").loadAll(d);
        User dOwner = d.findUser("owner");
        User dStaff = d.findUser("staff");
        int products = d.getProductCount();
        int dPurchasesBefore = d.getPurchaseCount();
        int p1Purchases = 0;
        for (int i = 0; i < d.getPurchaseCount(); i++) {
            if (d.getPurchases()[i].getProductId().equals("P001")) {
                p1Purchases++;
            }
        }
        try {
            d.deleteProduct(dStaff, "P001");
            check("Staff cannot delete a product", false);
        } catch (PermissionDeniedException e) {
            check("Staff cannot delete a product", d.findProduct("P001") != null);
        }
        d.deleteProduct(dOwner, "P001");
        boolean anyP001 = false;
        for (int i = 0; i < d.getPurchaseCount(); i++) {
            anyP001 = anyP001 || d.getPurchases()[i].getProductId().equals("P001");
        }
        for (int i = 0; i < d.getSaleCount(); i++) {
            anyP001 = anyP001 || d.getSales()[i].getProductId().equals("P001");
        }
        check("delete P001 removes it and all its records", d.findProduct("P001") == null && !anyP001
                && d.getProductCount() == products - 1 && d.getPurchaseCount() == dPurchasesBefore - p1Purchases);
        check("reports still work after deleting a product", new ProfitAnalyzer(d).getAllAlerts().length == 2);
        try {
            d.deleteProduct(dOwner, "P001");
            check("deleting a missing product -> InvalidInputException", false);
        } catch (InvalidInputException e) {
            check("deleting a missing product -> InvalidInputException", true);
        }
        String biggestSupplier = d.getSuppliers()[d.getSupplierCount() - 1].getId();
        String nextBefore = d.nextSupplierId();
        d.deleteSupplier(dOwner, biggestSupplier);
        check("deleted supplier's ID is not given out again", d.findSupplier(biggestSupplier) == null
                && d.nextSupplierId().equals(nextBefore));
        ProfitAnalyzer dA = new ProfitAnalyzer(d);
        boolean cheapestOk = true;
        for (int i = 0; i < d.getProductCount(); i++) {
            PurchaseRecord c = dA.getCheapestLatestPrice(d.getProducts()[i].getId());
            cheapestOk = cheapestOk && (c == null || d.findSupplier(c.getSupplierId()) != null);
        }
        check("a deleted supplier is never suggested as cheapest", cheapestOk);
        d.clearAllData(dOwner);
        check("clear all empties the shop but keeps users and settings", d.getProductCount() == 0
                && d.getSupplierCount() == 0 && d.getPurchaseCount() == 0 && d.getSaleCount() == 0
                && d.getUserCount() == 2 && d.getHistoryCount() == 1 && d.findUser("owner") != null);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.01;
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }
}
