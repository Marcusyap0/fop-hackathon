package pricehikealert;

import java.io.IOException;

/**
 * Main - starting point of PriceHikeAlert.
 * For now it loads the data and prints and saves both reports.
 * The text menu replaces this in the next step.
 */
public class Main {

    public static void main(String[] args) {
        Store store = new Store(new FileManager("data"));
        ProfitAnalyzer analyzer = new ProfitAnalyzer(store);
        ReportGenerator reports = new ReportGenerator(store, analyzer, "reports");

        System.out.println(reports.buildProfitReport());
        System.out.println(reports.buildAlertReport());
        try {
            System.out.println("Saved " + reports.saveProfitReport() + " and " + reports.saveAlertReport());
        } catch (IOException e) {
            System.out.println("Could not save reports: " + e.getMessage());
        }
    }
}
