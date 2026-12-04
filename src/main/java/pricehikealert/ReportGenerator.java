package pricehikealert;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * ReportGenerator - builds the profit report and the price-hike alert report as text,
 * and saves them as .txt files in the reports folder.
 * It only builds text; the text menu or GUI decides how to show it.
 */
public class ReportGenerator {

    private Store store;
    private ProfitAnalyzer analyzer;
    private String folder;

    public ReportGenerator(Store store, ProfitAnalyzer analyzer, String folder) {
        this.store = store;
        this.analyzer = analyzer;
        this.folder = folder;
    }

    /** Builds the profit report: one row per product, products below target marked with "!". */
    public String buildProfitReport() {
        String text = "PROFIT REPORT (" + java.time.LocalDate.now() + ")\n";
        text = text + String.format("Target margin: %.1f%%%n%n", store.getTargetMarginPercent());
        // The Product column is as wide as the longest name, so long names never push the other columns out of line.
        int nameWidth = "Product".length();
        for (int i = 0; i < store.getProductCount(); i++) {
            nameWidth = Math.max(nameWidth, store.getProducts()[i].getName().length());
        }
        String nameColumn = "%-" + nameWidth + "s";
        text = text + String.format("%-6s " + nameColumn + " %9s %9s %8s %6s %10s%n",
                "ID", "Product", "Price", "Cost", "Margin", "Sold", "Revenue");
        int belowTarget = 0;
        for (int i = 0; i < store.getProductCount(); i++) {
            Product p = store.getProducts()[i];
            String costText = "-";
            String marginText = "no cost";
            String flag = "";
            if (analyzer.hasPurchases(p.getId())) {
                try {
                    double margin = analyzer.getMarginPercent(p);
                    costText = String.format("%.2f", analyzer.getLatestCost(p.getId()));
                    marginText = String.format("%.1f%%", margin);
                    if (margin < store.getTargetMarginPercent()) {
                        flag = "  ! below target";
                        belowTarget++;
                    }
                } catch (InvalidInputException e) {
                    marginText = "no cost"; // cannot happen after hasPurchases, kept for safety
                }
            }
            text = text + String.format("%-6s " + nameColumn + " %9.2f %9s %8s %6d %10.2f%s%n",
                    p.getId(), p.getName(), p.getSellingPrice(), costText, marginText,
                    analyzer.getUnitsSold(p.getId()), analyzer.getRevenue(p.getId()), flag);
        }
        text = text + "\n" + belowTarget + " of " + store.getProductCount() + " products are below the target margin.\n";
        return text;
    }

    /** Builds the alert report: every product whose latest cost jumped above the threshold. */
    public String buildAlertReport() {
        CostAlert[] alerts = analyzer.getAllAlerts();
        String text = "PRICE-HIKE ALERTS (" + java.time.LocalDate.now() + ")\n";
        text = text + String.format("Alert when latest cost is more than %.1f%% above the average of the previous %d purchases.%n%n",
                store.getAlertThresholdPercent(), ProfitAnalyzer.EARLIER_PURCHASES);
        if (alerts.length == 0) {
            return text + "No price hikes found.\n";
        }
        for (int i = 0; i < alerts.length; i++) {
            CostAlert a = alerts[i];
            text = text + String.format("%d. %s %s: cost RM%.2f -> RM%.2f (+%.1f%%)%n", i + 1,
                    a.getProduct().getId(), a.getProduct().getName(),
                    a.getPreviousAverageCost(), a.getLatestCost(), a.getIncreasePercent());
            PurchaseRecord[] bySupplier = analyzer.getLatestPricePerSupplier(a.getProduct().getId());
            for (int j = 0; j < bySupplier.length; j++) {
                Supplier s = store.findSupplier(bySupplier[j].getSupplierId());
                String supplierName = (s == null) ? bySupplier[j].getSupplierId() : s.getName();
                text = text + String.format("     latest from %s: RM%.2f on %s%n",
                        supplierName, bySupplier[j].getUnitCost(), bySupplier[j].getDate());
            }
        }
        return text;
    }

    /** Saves the profit report to reports/profit_report.txt and returns the file path. */
    public String saveProfitReport() throws IOException {
        return saveText("profit_report.txt", buildProfitReport());
    }

    /** Saves the alert report to reports/alert_report.txt and returns the file path. */
    public String saveAlertReport() throws IOException {
        return saveText("alert_report.txt", buildAlertReport());
    }

    /** Writes text to a file in the reports folder, replacing the old report. */
    private String saveText(String fileName, String text) throws IOException {
        File dir = new File(folder);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(dir, fileName);
        PrintWriter writer = new PrintWriter(file, "UTF-8");
        writer.print(text);
        writer.close();
        return file.getPath();
    }
}
