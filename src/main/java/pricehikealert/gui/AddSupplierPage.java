package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JTextField;
import pricehikealert.DuplicateIdException;
import pricehikealert.InvalidInputException;
import pricehikealert.PermissionDeniedException;

/**
 * AddSupplierPage - adds a new supplier (menu item 5, Owner only).
 */
public class AddSupplierPage extends Page {

    private JTextField idField = field();
    private JTextField nameField = field();
    private JTextField contactField = field();

    public AddSupplierPage(MainFrame app) {
        super(app, "Add a supplier", "Suppliers appear in the purchase form and in the price comparison.");
        idField.setEditable(false); // the ID is made by Store.nextSupplierId()
        addRow("Supplier ID (made for you)", idField);
        addRow("Supplier name", nameField);
        addRow("Contact (phone or email)", contactField);
        addButton("Add supplier");
    }

    @Override
    public void refresh() {
        clearMessage();
        idField.setText(app.getStore().nextSupplierId());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String id = app.getStore().createSupplier(app.getUser(), nameField.getText(), contactField.getText());
            showSuccess("Supplier " + id + " added.");
            idField.setText(app.getStore().nextSupplierId());
            nameField.setText("");
            contactField.setText("");
        } catch (PermissionDeniedException ex) {
            showError(ex);
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (DuplicateIdException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
