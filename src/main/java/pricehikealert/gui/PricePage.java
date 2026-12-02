package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import pricehikealert.InvalidInputException;
import pricehikealert.InvalidPriceException;
import pricehikealert.PermissionDeniedException;
import pricehikealert.Product;
import pricehikealert.ProfitAnalyzer;

/**
 * PricePage - changes a product's selling price (menu item 6, Owner only).
 * Shows the latest cost, current margin and the price that would hit the target.
 */
public class PricePage extends Page {

    private JComboBox<String> productBox = new JComboBox<String>();
    private JLabel info = Theme.label(" ", Theme.BODY, Theme.SLATE);
    private JTextField priceField = field();
    private boolean loading = false; // true while the drop-down is being refilled

    public PricePage(MainFrame app) {
        super(app, "Change selling price", "Only the Owner can change prices.");
        productBox.addActionListener(this);
        addRow("Product", productBox);
        addRow("Now", info);
        addRow("New selling price (RM)", priceField);
        addButton("Save price");
    }

    @Override
    public void refresh() {
        loading = true;
        fillProducts(productBox);
        loading = false;
        showInfo();
        clearMessage();
    }

    /** Shows the selected product's price, cost, margin and the price for the target margin. */
    private void showInfo() {
        try {
            Product p = app.getStore().getProduct(selectedId(productBox, "product"));
            ProfitAnalyzer analyzer = app.getAnalyzer();
            if (!analyzer.hasPurchases(p.getId())) {
                info.setText(String.format("RM%.2f (no purchase yet, cost unknown)", p.getSellingPrice()));
                return;
            }
            double cost = analyzer.getLatestCost(p.getId());
            double target = app.getStore().getTargetMarginPercent();
            info.setText(String.format("RM%.2f, cost RM%.2f, margin %.1f%%. For %.0f%% margin: RM%.2f",
                    p.getSellingPrice(), cost, analyzer.getMarginPercent(p), target, analyzer.suggestPrice(cost, target)));
        } catch (InvalidInputException e) {
            info.setText(" ");
        } catch (InvalidPriceException e) {
            info.setText(e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == productBox) {
            if (!loading) {
                showInfo();
            }
            return;
        }
        try {
            String productId = selectedId(productBox, "product");
            double price = readDouble(priceField, "Selling price");
            app.getStore().changeSellingPrice(app.getUser(), productId, price);
            showSuccess(String.format("Price saved: RM%.2f.", price));
            priceField.setText("");
            showInfo();
        } catch (PermissionDeniedException ex) {
            showError(ex);
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (InvalidPriceException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
