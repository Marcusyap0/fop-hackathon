package pricehikealert.gui;

import java.awt.event.ActionEvent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import pricehikealert.InvalidInputException;
import pricehikealert.Product;
import pricehikealert.ProfitAnalyzer;
import pricehikealert.Store;

/**
 * StockPage - lists every product and its stock (menu item 3, Owner and Staff).
 * The Owner also sees latest cost and margin; Staff does not (decided by canManagePricing()).
 */
public class StockPage extends Page {

    private DefaultTableModel model = new DefaultTableModel();
    private JTable table = new JTable(model);

    public StockPage(MainFrame app) {
        super(app, "Stock", "Every product, its selling price and how many are left.");
        Theme.styleTable(table);
        body.add(new JScrollPane(table));
    }

    @Override
    public void refresh() {
        Store store = app.getStore();
        ProfitAnalyzer analyzer = app.getAnalyzer();
        boolean owner = app.getUser().canManagePricing();
        if (owner) {
            model.setColumnIdentifiers(new String[] {"ID", "Product", "Price (RM)", "Stock", "Latest cost (RM)", "Margin", "Status"});
            Theme.columnWidths(table, new int[] {50, 200, 80, 55, 110, 70, 190});
        } else {
            model.setColumnIdentifiers(new String[] {"ID", "Product", "Price (RM)", "Stock"});
            Theme.columnWidths(table, new int[] {60, 300, 100, 80});
        }
        model.setRowCount(0);
        for (int i = 0; i < store.getProductCount(); i++) {
            Product p = store.getProducts()[i];
            String price = String.format("%.2f", p.getSellingPrice());
            if (!owner) {
                model.addRow(new Object[] {p.getId(), p.getName(), price, p.getStock()});
                continue;
            }
            String cost = "-";
            String margin = "-";
            String status = "No purchase yet";
            try {
                if (analyzer.hasPurchases(p.getId())) {
                    cost = String.format("%.2f", analyzer.getLatestCost(p.getId()));
                    margin = String.format("%.1f%%", analyzer.getMarginPercent(p));
                    status = analyzer.isBelowTarget(p) ? "Below target" : "OK";
                    if (analyzer.checkForAlert(p) != null) {
                        status = status + ", price hike";
                    }
                }
            } catch (InvalidInputException e) {
                status = e.getMessage();
            }
            model.addRow(new Object[] {p.getId(), p.getName(), price, p.getStock(), cost, margin, status});
        }
        clearMessage();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // this page has no buttons
    }
}
