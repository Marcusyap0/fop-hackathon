package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JTextField;
import pricehikealert.InvalidInputException;
import pricehikealert.InvalidPriceException;
import pricehikealert.PermissionDeniedException;
import pricehikealert.Store;

/**
 * SettingsPage - sets the target margin and the alert threshold (menu item 7, Owner only).
 */
public class SettingsPage extends Page {

    private JTextField targetField = field();
    private JTextField thresholdField = field();
    private JButton demoButton;
    private JButton clearButton;

    public SettingsPage(MainFrame app) {
        super(app, "Target margin and alert threshold",
                "Products below the target margin are flagged. A cost rise above the threshold creates an alert.");
        addRow("Target margin (%)", targetField);
        addRow("Alert threshold (%)", thresholdField);
        addButton("Save settings");
        demoButton = addPlainButton("Data", "Load demo data");
        clearButton = addPlainButton("", "Clear all data");
    }

    @Override
    public void refresh() {
        Store store = app.getStore();
        targetField.setText("" + store.getTargetMarginPercent());
        thresholdField.setText("" + store.getAlertThresholdPercent());
        clearMessage();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == demoButton || e.getSource() == clearButton) {
            changeAllData(e.getSource() == clearButton);
            return;
        }
        try {
            double target = readDouble(targetField, "Target margin");
            double threshold = readDouble(thresholdField, "Alert threshold");
            app.getStore().updateSettings(app.getUser(), target, threshold);
            showSuccess("Settings saved.");
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (InvalidPriceException ex) {
            showError(ex);
        } catch (PermissionDeniedException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }

    /**
     * Owner only: "Clear all data" empties the shop, "Load demo data" puts back the sample shop.
     * Users and settings stay either way, so the Owner can still log in.
     */
    private void changeAllData(boolean clear) {
        String question = clear ? "Delete every product, supplier, purchase, sale and history line?"
                : "Replace all records with the demo shop?";
        if (!confirm(question)) {
            return;
        }
        try {
            if (clear) {
                app.getStore().clearAllData(app.getUser());
                showSuccess("All shop data cleared.");
            } else {
                app.getStore().resetToDemo(app.getUser(), "demo-data");
                showSuccess("Demo data loaded.");
            }
        } catch (PermissionDeniedException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
