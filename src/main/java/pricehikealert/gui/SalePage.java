package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import pricehikealert.InsufficientStockException;
import pricehikealert.InvalidInputException;
import pricehikealert.Product;
import pricehikealert.SaleRecord;

/**
 * SalePage - records a sale at the current selling price (menu item 2, Owner and Staff).
 * Selling more than the stock is refused by the back end with InsufficientStockException.
 */
public class SalePage extends Page {

    private JComboBox<String> productBox = new JComboBox<String>();
    private JTextField quantityField = field();

    public SalePage(MainFrame app) {
        super(app, "Record a sale", "The sale uses the product's current selling price. You cannot sell more than you have.");
        addRow("Product", productBox);
        addRow("Quantity", quantityField);
        addButton("Save sale");
    }

    @Override
    public void refresh() {
        fillProducts(productBox);
        clearMessage();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String productId = selectedId(productBox, "product");
            int quantity = readInt(quantityField, "Quantity");
            SaleRecord sale = app.getStore().recordSale(productId, quantity);
            Product product = app.getStore().getProduct(productId);
            showSuccess(String.format("Saved: %d x RM%.2f = RM%.2f. %s stock left: %d.", sale.getQuantity(),
                    sale.getUnitPrice(), sale.getTotal(), product.getName(), product.getStock()));
            quantityField.setText("");
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (InsufficientStockException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
