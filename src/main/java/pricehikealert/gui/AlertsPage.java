package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import pricehikealert.CostAlert;
import pricehikealert.InvalidInputException;
import pricehikealert.ProfitAnalyzer;
import pricehikealert.PurchaseRecord;
import pricehikealert.Store;
import pricehikealert.Supplier;

/**
 * AlertsPage - lists products whose latest cost jumped above the alert threshold
 * (menu item 8, Owner only), with the cheapest latest supplier price for comparison.
 */
public class AlertsPage extends Page {

    private DefaultTableModel model = new DefaultTableModel(new String[] {
        "Product", "Earlier avg cost", "Latest cost", "Rise", "Margin now", "Cheapest latest price"}, 0);
    private JTable table = new JTable(model);

    public AlertsPage(MainFrame app) {
        super(app, "Price-hike alerts", "Products whose latest cost rose more than the alert threshold above the average of the 3 purchases before it.");
        Theme.styleTable(table);
        Theme.columnWidths(table, new int[] {180, 120, 95, 65, 95, 250});
        addButton("Save alert report to file");
        body.add(new JScrollPane(table));
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        if (!app.getUser().canManagePricing()) {
            return;   // the menu already hides this page from Staff; this is a second guard
        }
        Store store = app.getStore();
        ProfitAnalyzer analyzer = app.getAnalyzer();
        CostAlert[] alerts = analyzer.getAllAlerts();
        model.setRowCount(0);
        for (int i = 0; i < alerts.length; i++) {
            CostAlert a = alerts[i];
            String margin;
            try {
                margin = String.format("%.1f%%", analyzer.getMarginPercent(a.getProduct()));
            } catch (InvalidInputException e) {
                margin = "-";
            }
            String cheapest = "Only one supplier";
            PurchaseRecord best = analyzer.getCheapestLatestPrice(a.getProduct().getId());
            if (best != null) {
                Supplier s = store.findSupplier(best.getSupplierId());
                cheapest = String.format("RM%.2f from %s", best.getUnitCost(), (s == null) ? best.getSupplierId() : s.getName());
            }
            model.addRow(new Object[] {a.getProduct().getName(),
                String.format("RM%.2f", a.getPreviousAverageCost()), String.format("RM%.2f", a.getLatestCost()),
                String.format("+%.1f%%", a.getIncreasePercent()), margin, cheapest});
        }
        if (alerts.length == 0) {
            showSuccess("No price hikes right now.");
        } else {
            showWarning(alerts.length + " product(s) with a price hike above "
                    + store.getAlertThresholdPercent() + "%. Use \"Ask AI about an alert\" to draft a message.");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            showSuccess("Saved to " + app.getReports().saveAlertReport());
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
