package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import pricehikealert.CostAlert;
import pricehikealert.InsufficientStockException;
import pricehikealert.InvalidInputException;
import pricehikealert.InvalidPriceException;
import pricehikealert.PermissionDeniedException;
import pricehikealert.Product;
import pricehikealert.SaleRecord;

/**
 * RecordPage - records a purchase (menu item 1) or a sale (menu item 2) on one screen,
 * switched with the Purchase | Sale toggle at the top. Owner and Staff can both use it.
 * A purchase warns at once if the new cost triggers a price-hike alert; selling more than
 * the stock is refused by the back end with InsufficientStockException.
 */
public class RecordPage extends Page {

    private boolean purchaseMode = true;
    private JButton purchaseTab = Theme.button("Purchase (stock in)", false);
    private JButton saleTab = Theme.button("Sale (stock out)", false);
    private JComboBox<String> productBox = new JComboBox<String>();
    private JComboBox<String> supplierBox = new JComboBox<String>();
    private JTextField quantityField = field();
    private JTextField costField = field();
    private JButton saveButton = Theme.button("Save purchase", true);
    private JButton undoButton = Theme.button("Undo last save", false);
    // The record just saved here, so "Undo last save" can cancel exactly that one.
    private boolean undoIsPurchase;
    private int undoIndex = -1;
    private String undoProductId;
    private String undoSupplierId;
    private int undoQuantity;
    private double undoCost;
    private String undoDate;
    private JLabel info = Theme.label(" ", Theme.SMALL, Theme.SLATE);
    private RoundPanel card = Theme.card();
    private JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));

    public RecordPage(MainFrame app) {
        super(app, "Record", "A delivery from a supplier (stock in) or a sale to a customer (stock out).");
        JPanel toggle = new JPanel(new GridLayout(1, 2, 6, 0));
        toggle.setOpaque(false);
        toggle.add(purchaseTab);
        toggle.add(saleTab);
        purchaseTab.addActionListener(this);
        saleTab.addActionListener(this);
        productBox.addActionListener(this);
        saveButton.addActionListener(this);
        undoButton.addActionListener(this);
        undoButton.setVisible(false);

        card.setLayout(new BorderLayout(0, 14));
        card.add(toggle, BorderLayout.NORTH);
        form.setOpaque(false);
        card.add(form, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(460, 520));
        JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        holder.setOpaque(false);
        holder.add(card);
        body.add(holder, BorderLayout.NORTH);
        buildForm();
    }

    /** Switches between purchase and sale before the page is shown. */
    public void setPurchaseMode(boolean purchase) {
        purchaseMode = purchase;
        buildForm();
    }

    /** Rebuilds the form for the current mode: a sale has no supplier or cost. */
    private void buildForm() {
        form.removeAll();
        addField("Product", productBox);
        form.add(info);
        if (purchaseMode) {
            addField("Supplier", supplierBox);
        }
        addField("Quantity", quantityField);
        if (purchaseMode) {
            addField("Unit cost (RM)", costField);
        }
        form.add(Theme.label(" ", Theme.SMALL, Theme.SLATE));
        form.add(saveButton);
        form.add(undoButton);
        form.add(Theme.label(purchaseMode ? "The new cost is compared with the last 3 deliveries."
                : "Uses the current selling price.", Theme.SMALL, Theme.SLATE));
        saveButton.setText(purchaseMode ? "Save purchase" : "Save sale");
        styleTab(purchaseTab, purchaseMode);
        styleTab(saleTab, !purchaseMode);
        form.revalidate();
        form.repaint();
    }

    private void addField(String label, JComponent input) {
        form.add(Theme.label(label, Theme.BOLD, Theme.INK));
        input.setPreferredSize(new Dimension(300, 36));
        form.add(input);
    }

    /** The selected half of the toggle is dark, the other is white. */
    private void styleTab(JButton tab, boolean selected) {
        tab.setBackground(selected ? Theme.INK : Theme.SURFACE);
        tab.setForeground(selected ? java.awt.Color.WHITE : Theme.SLATE);
    }

    @Override
    public void refresh() {
        fillProducts(productBox);
        fillSuppliers(supplierBox);
        supplierBox.setSelectedIndex(-1); // no default: the supplier must be chosen for every delivery
        showInfo();
        clearMessage();
    }

    /** Shows the chosen product's stock and price under the drop-down. */
    private void showInfo() {
        try {
            Product p = app.getStore().getProduct(selectedId(productBox, "product"));
            String text = String.format("%d in stock · sells at RM%.2f", p.getStock(), p.getSellingPrice());
            if (purchaseMode) {
                text = "<html>" + text + "<br>" + app.getAnalyzer().getLastPaidText(p.getId()) + "</html>";
            }
            info.setText(text);
        } catch (InvalidInputException e) {
            info.setText(" ");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == purchaseTab || e.getSource() == saleTab) {
            setPurchaseMode(e.getSource() == purchaseTab);
            showInfo();
            clearMessage();
            return;
        }
        if (e.getSource() == productBox) {
            showInfo();
            return;
        }
        try {
            if (e.getSource() == undoButton) {
                undoLastSave();
                return;
            }
            if (purchaseMode) {
                savePurchase();
            } else {
                saveSale();
            }
            quantityField.setText("");
            costField.setText("");
            supplierBox.setSelectedIndex(-1);
            showInfo();
        } catch (InvalidInputException ex) {
            showError(ex);
        } catch (InvalidPriceException ex) {
            showError(ex);
        } catch (InsufficientStockException ex) {
            showError(ex);
        } catch (PermissionDeniedException ex) {
            showError(ex);
        } catch (IOException ex) {
            showError(ex);
        }
    }

    private void savePurchase() throws InvalidInputException, InvalidPriceException, PermissionDeniedException, IOException {
        app.getStore().checkMenuAccess(app.getUser(), 1);
        String productId = selectedId(productBox, "product");
        String supplierId = selectedId(supplierBox, "supplier");
        int quantity = readInt(quantityField, "Quantity");
        double cost = readDouble(costField, "Unit cost");
        app.getStore().recordPurchase(app.getUser(), productId, supplierId, quantity, cost);
        rememberForUndo(true, app.getStore().getPurchaseCount() - 1, productId, quantity);
        undoSupplierId = supplierId;
        undoCost = cost;

        Product product = app.getStore().getProduct(productId);
        CostAlert alert = app.getAnalyzer().checkForAlert(product);
        if (alert != null && app.getUser().canManagePricing()) { // price hikes are shown to the Owner only
            showWarning(String.format("Saved. PRICE-HIKE ALERT: %s cost is up %.1f%% (RM%.2f -> RM%.2f). See Home.",
                    product.getName(), alert.getIncreasePercent(), alert.getPreviousAverageCost(), alert.getLatestCost()));
        } else {
            showSuccess("Saved. " + product.getName() + " stock is now " + product.getStock() + ".");
        }
    }

    private void saveSale() throws InvalidInputException, InsufficientStockException, PermissionDeniedException, IOException {
        app.getStore().checkMenuAccess(app.getUser(), 2);
        String productId = selectedId(productBox, "product");
        int quantity = readInt(quantityField, "Quantity");
        SaleRecord sale = app.getStore().recordSale(app.getUser(), productId, quantity);
        rememberForUndo(false, app.getStore().getSaleCount() - 1, productId, quantity);
        undoDate = sale.getDate();
        Product product = app.getStore().getProduct(productId);
        showSuccess(String.format("Saved: %d x RM%.2f = RM%.2f. %s stock left: %d.", sale.getQuantity(),
                sale.getUnitPrice(), sale.getTotal(), product.getName(), product.getStock()));
    }

    private void rememberForUndo(boolean purchase, int index, String productId, int quantity) {
        undoIsPurchase = purchase;
        undoIndex = index;
        undoProductId = productId;
        undoQuantity = quantity;
        undoButton.setVisible(true);
    }

    /** Cancels the record saved last on this page (a typo in the cost, the wrong product...). */
    private void undoLastSave() throws InvalidInputException, InsufficientStockException, PermissionDeniedException, IOException {
        if (undoIsPurchase) {
            app.getStore().cancelPurchase(app.getUser(), undoIndex, undoProductId, undoSupplierId, undoQuantity, undoCost);
        } else {
            app.getStore().cancelSale(app.getUser(), undoIndex, undoProductId, undoQuantity, undoDate);
        }
        undoButton.setVisible(false);
        undoIndex = -1;
        showInfo();
        showSuccess("Cancelled. Stock is back to " + app.getStore().getProduct(undoProductId).getStock() + ".");
    }
}
