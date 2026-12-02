package pricehikealert;

import java.io.IOException;

/**
 * Main - starting point of PriceHikeAlert.
 * For now it loads the data files, saves them back, and loads them again
 * to prove nothing is lost. The menus come in later steps.
 */
public class Main {

    public static void main(String[] args) {
        String folder = (args.length > 0) ? args[0] : "data";

        Store store = new Store();
        FileManager files = new FileManager(folder);
        files.loadAll(store);
        printSummary("Loaded", store, files);

        try {
            files.saveAll(store);
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }

        Store reloaded = new Store();
        files.loadAll(reloaded);
        printSummary("Reloaded after saving", reloaded, files);

        Product first = reloaded.findProduct("P001");
        if (first == null) {
            System.out.println("P001 not found (no product data yet).");
        } else {
            System.out.println("P001 after reload: " + first.getName() + ", RM" + first.getSellingPrice()
                    + ", stock " + first.getStock());
        }
    }

    /** Prints how many objects of each kind are in the store. */
    private static void printSummary(String title, Store store, FileManager files) {
        System.out.println(title + ": " + store.getUserCount() + " users, "
                + store.getProductCount() + " products, " + store.getSupplierCount() + " suppliers, "
                + store.getPurchaseCount() + " purchases, " + store.getSaleCount() + " sales, "
                + "target " + store.getTargetMarginPercent() + "%, alert " + store.getAlertThresholdPercent()
                + "%, skipped lines " + files.getSkippedLines());
    }
}
