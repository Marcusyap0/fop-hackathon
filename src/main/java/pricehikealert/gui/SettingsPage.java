package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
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

    public SettingsPage(MainFrame app) {
        super(app, "Target margin and alert threshold",
                "Products below the target margin are flagged. A cost rise above the threshold creates an alert.");
        addRow("Target margin (%)", targetField);
        addRow("Alert threshold (%)", thresholdField);
        addButton("Save settings");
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
}
