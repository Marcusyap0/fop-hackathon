package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import pricehikealert.CostAlert;
import pricehikealert.InvalidInputException;
import pricehikealert.InvalidPriceException;
import pricehikealert.Product;

/**
 * PurchasePage - records a delivery from a supplier (menu item 1, Owner and Staff).
 * After saving, it warns at once if the new cost triggers a price-hike alert.
 */
public class PurchasePage extends Page {

    private JComboBox<String> productBox = new JComboBox<String>();
    private JComboBox<String> supplierBox = new JComboBox<String>();
    private JTextField quantityField = field();
    private JTextField costField = field();

    public PurchasePage(MainFrame app) {
        super(app, "Record a purchase", "Enter a delivery from a supplier. Stock goes up and the cost is checked for a price hike.");
        addRow("Product", productBox);
        addRow("Supplier", supplierBox);
        addRow("Quantity", quantityField);
        addRow("Unit cost (RM)", costField);
        addButton("Save purchase");
    }

    @Override
    public void refresh() {
        fillProducts(productBox);
        fillSuppliers(supplierBox);
        clearMessage();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String productId = selectedId(productBox, "product");
            String supplierId = selectedId(supplierBox, "supplier");
            int quantity = readInt(quantityField, "Quantity");
            double cost = readDouble(costField, "Unit cost");
            app.getStore().recordPurchase(productId, supplierId, quantity, cost);

            Product product = app.getStore().getProduct(productId);
            CostAlert alert = app.getAnalyzer().checkForAlert(product);
            if (alert != null) {
                showWarning(String.format("Saved. PRICE-HIKE ALERT: %s cost is up %.1f%% (RM%.2f -> RM%.2f).",
                        product.getName(), alert.getIncreasePercent(), alert.getPreviousAverageCost(), alert.getLatestCost()));
            } else {
                showSuccess("Saved. " + product.getName() + " stock is now " + product.getStock() + ".");
            }
            quantityField.setText("");
            costField.setText("");
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (InvalidPriceException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
