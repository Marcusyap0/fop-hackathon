package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import pricehikealert.DuplicateIdException;
import pricehikealert.InvalidInputException;
import pricehikealert.InvalidPriceException;
import pricehikealert.PermissionDeniedException;

/**
 * AddProductPage - adds a new product with zero stock (menu item 4, Owner only).
 * The ID is made by Store.nextProductId(), so nobody can mistype it; the box only shows it.
 */
public class AddProductPage extends Page {

    private JTextField idField = field();
    private JTextField nameField = field();
    private JTextField priceField = field();
    private JComboBox<String> deleteBox = new JComboBox<String>();
    private JButton deleteButton;

    public AddProductPage(MainFrame app) {
        super(app, "Add a product", "New products start with 0 stock. Record a purchase to add stock.");
        idField.setEditable(false);
        addRow("Product ID (made for you)", idField);
        addRow("Product name", nameField);
        addRow("Selling price (RM)", priceField);
        addButton("Add product");
        addRow("Delete a product", deleteBox);
        deleteButton = addPlainButton("", "Delete product");
    }

    @Override
    public void refresh() {
        clearMessage();
        fillProducts(deleteBox);
        idField.setText(app.getStore().nextProductId());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == deleteButton) {
            deleteSelected();
            return;
        }
        try {
            double price = readDouble(priceField, "Selling price");
            String id = app.getStore().createProduct(app.getUser(), nameField.getText(), price);
            showSuccess("Product " + id + " added.");
            idField.setText(app.getStore().nextProductId());
            nameField.setText("");
            priceField.setText("");
            fillProducts(deleteBox); // the new product can be deleted too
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

    /** Owner only: deletes the product chosen in the drop-down, after a Yes / No question. */
    private void deleteSelected() {
        try {
            String id = selectedId(deleteBox, "product");
            if (!confirm("Delete " + deleteBox.getSelectedItem() + "? Its purchases and sales are deleted too.")) {
                return;
            }
            app.getStore().deleteProduct(app.getUser(), id);
            refresh(); // reloads the drop-down; it also clears the message, so the success line comes after
            showSuccess("Product " + id + " deleted.");
        } catch (PermissionDeniedException ex) {
            showError(ex);
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
