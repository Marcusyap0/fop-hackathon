package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JTextField;
import pricehikealert.DuplicateIdException;
import pricehikealert.InvalidInputException;
import pricehikealert.InvalidPriceException;
import pricehikealert.PermissionDeniedException;

/**
 * AddProductPage - adds a new product with zero stock (menu item 4, Owner only).
 */
public class AddProductPage extends Page {

    private JTextField idField = field();
    private JTextField nameField = field();
    private JTextField priceField = field();

    public AddProductPage(MainFrame app) {
        super(app, "Add a product", "New products start with 0 stock. Record a purchase to add stock.");
        addRow("Product ID (e.g. P007)", idField);
        addRow("Product name", nameField);
        addRow("Selling price (RM)", priceField);
        addButton("Add product");
    }

    @Override
    public void refresh() {
        clearMessage();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            double price = readDouble(priceField, "Selling price");
            app.getStore().createProduct(app.getUser(), idField.getText(), nameField.getText(), price);
            showSuccess("Product " + idField.getText().trim().toUpperCase() + " added.");
            idField.setText("");
            nameField.setText("");
            priceField.setText("");
        } catch (PermissionDeniedException ex) {
            showError(ex);
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (InvalidPriceException ex) {
            showError(ex);
        } catch (DuplicateIdException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
