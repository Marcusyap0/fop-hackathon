package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
    private JComboBox<String> deleteBox = new JComboBox<String>();
    private JButton deleteButton;

    public AddSupplierPage(MainFrame app) {
        super(app, "Add a supplier", "Suppliers appear in the purchase form and in the price comparison.");
        idField.setEditable(false); // the ID is made by Store.nextSupplierId()
        addRow("Supplier ID (made for you)", idField);
        addRow("Supplier name", nameField);
        addRow("Contact (phone number)", contactField);
        addButton("Add supplier");
        addRow("Delete a supplier", deleteBox);
        deleteButton = addPlainButton("", "Delete supplier");
    }

    @Override
    public void refresh() {
        clearMessage();
        fillSuppliers(deleteBox);
        idField.setText(app.getStore().nextSupplierId());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == deleteButton) {
            deleteSelected();
            return;
        }
        try {
            String id = app.getStore().createSupplier(app.getUser(), nameField.getText(), contactField.getText());
            showSuccess("Supplier " + id + " added.");
            idField.setText(app.getStore().nextSupplierId());
            nameField.setText("");
            contactField.setText("");
            fillSuppliers(deleteBox); // the new supplier can be deleted too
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

    /** Owner only: deletes the supplier chosen in the drop-down, after a Yes / No question. */
    private void deleteSelected() {
        try {
            String id = selectedId(deleteBox, "supplier");
            if (!confirm("Delete " + deleteBox.getSelectedItem() + "? Its old purchases stay in the cost history.")) {
                return;
            }
            app.getStore().deleteSupplier(app.getUser(), id);
            refresh(); // reloads the drop-down; it also clears the message, so the success line comes after
            showSuccess("Supplier " + id + " deleted.");
        } catch (PermissionDeniedException ex) {
            showError(ex);
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
