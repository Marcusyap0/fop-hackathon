package pricehikealert.gui;

import java.awt.event.ActionEvent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import pricehikealert.InvalidInputException;
import pricehikealert.Product;
import pricehikealert.ProfitAnalyzer;
import pricehikealert.Store;

/**
 * StockPage - lists every product and its stock (menu item 3, Owner and Staff).
 * The Owner also sees latest cost and margin; Staff does not (decided by canManagePricing()).
 * The search box keeps only products whose ID or name matches (Store.searchProducts loops over them).
 */
public class StockPage extends Page {

    private DefaultTableModel model = new DefaultTableModel();
    private JTable table = new JTable(model);
    private JTextField searchField = field();

    public StockPage(MainFrame app) {
        super(app, "Stock", "Every product, its selling price and how many are left.");
        addRow("Search by name or ID", searchField);
        addButton("Search");
        searchField.addActionListener(this); // Enter also searches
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
        Product[] found = store.searchProducts(searchField.getText());
        for (int i = 0; i < found.length; i++) {
            Product p = found[i];
            String price = String.format("%.2f", p.getSellingPrice());
            if (!owner) {
                model.addRow(new Object[] {p.getId(), p.getName(), price, p.getStock()});
                continue;
            }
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
            model.addRow(new Object[] {p.getId(), p.getName(), price, p.getStock(), cost, margin, analyzer.getStatus(p)});
        }
        if (found.length == 0) {
            showWarning("No product matches \"" + searchField.getText().trim() + "\".");
        } else {
            clearMessage();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        refresh();
    }
}
