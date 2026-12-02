package pricehikealert.gui;

import java.awt.event.ActionEvent;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import pricehikealert.InvalidInputException;
import pricehikealert.InvalidPriceException;
import pricehikealert.Product;
import pricehikealert.ProfitAnalyzer;

/**
 * SimulationPage - "what price do I need?" (menu item 10, Owner only).
 * Selling price = latest cost / (1 - target margin). Nothing is saved.
 */
public class SimulationPage extends Page {

    private JComboBox<String> productBox = new JComboBox<String>();
    private JTextField targetField = field();

    public SimulationPage(MainFrame app) {
        super(app, "Pricing simulation", "Try a target margin and see the selling price you would need. Nothing is changed.");
        addRow("Product", productBox);
        addRow("Target margin to test (%)", targetField);
        addButton("Calculate");
    }

    @Override
    public void refresh() {
        fillProducts(productBox);
        targetField.setText("" + app.getStore().getTargetMarginPercent());
        clearMessage();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            Product p = app.getStore().getProduct(selectedId(productBox, "product"));
            ProfitAnalyzer analyzer = app.getAnalyzer();
            if (!analyzer.hasPurchases(p.getId())) {
                throw new InvalidInputException(p.getName() + " has no purchase yet, so its cost is unknown.");
            }
            double cost = analyzer.getLatestCost(p.getId());
            double target = readDouble(targetField, "Target margin");
            double price = analyzer.suggestPrice(cost, target);
            showSuccess(String.format("Cost RM%.2f, now RM%.2f (%.1f%%). For %.1f%% margin sell at RM%.2f (RM%+.2f).",
                    cost, p.getSellingPrice(), analyzer.getMarginPercent(p), target, price, price - p.getSellingPrice()));
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (InvalidPriceException ex) {
            showError(ex);
        }
    }
}
