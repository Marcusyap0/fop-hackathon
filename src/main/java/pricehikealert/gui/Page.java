package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import pricehikealert.InvalidInputException;
import pricehikealert.Product;
import pricehikealert.Store;
import pricehikealert.Supplier;

/**
 * Page - the abstract parent of every screen in the main window.
 * It gives each page a title, a form area, a message line and safe input helpers.
 * Every page overrides refresh() (reload its data) and actionPerformed() (handle its buttons).
 * Pages never calculate anything themselves; they call the back-end classes through MainFrame.
 */
public abstract class Page extends JPanel implements ActionListener {

    protected MainFrame app;
    protected JPanel body;
    private JPanel form;
    private JLabel message;

    public Page(MainFrame app, String title, String subtitle) {
        this.app = app;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(26, 32, 20, 32));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(Theme.label(title, Theme.TITLE, Theme.INK));
        header.add(Theme.label(subtitle, Theme.BODY, Theme.SLATE));
        add(header, BorderLayout.NORTH);

        body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        add(body, BorderLayout.CENTER);

        message = Theme.label(" ", Theme.BOLD, Theme.SLATE);
        add(message, BorderLayout.SOUTH);
    }

    /** Called every time the page is shown, so it always shows the latest data. */
    public abstract void refresh();

    // ---------- building the form ----------

    /** Adds a "label: input" row to this page's form (the form is created on first use). */
    protected void addRow(String label, JComponent input) {
        if (form == null) {
            form = new JPanel(new GridLayout(0, 2, 12, 10));
            form.setOpaque(false);
            JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            holder.setOpaque(false);
            holder.add(form);
            body.add(holder, BorderLayout.NORTH);
        }
        form.add(Theme.label(label, Theme.BODY, Theme.INK));
        input.setPreferredSize(new java.awt.Dimension(300, 38));
        form.add(input);
    }

    /** Adds a button to the form, wired to this page's actionPerformed. */
    protected JButton addButton(String text) {
        JButton b = Theme.button(text, true);
        b.addActionListener(this);
        addRow("", b);
        return b;
    }

    /** Adds a second, plain button to the form (e.g. Delete), also wired to actionPerformed. */
    protected JButton addPlainButton(String label, String text) {
        JButton b = Theme.button(text, false);
        b.addActionListener(this);
        addRow(label, b);
        return b;
    }

    /** Asks Yes / No before something that deletes data. */
    protected boolean confirm(String question) {
        return javax.swing.JOptionPane.showConfirmDialog(this, question, "Please confirm",
                javax.swing.JOptionPane.YES_NO_OPTION) == javax.swing.JOptionPane.YES_OPTION;
    }

    protected JTextField field() {
        JTextField f = new JTextField(16);
        f.addActionListener(this); // pressing Enter works like the button
        return f;
    }

    // ---------- messages ----------

    protected void showSuccess(String text) {
        message.setForeground(Theme.SUCCESS);
        message.setText(text);
    }

    protected void showWarning(String text) {
        message.setForeground(Theme.WARNING);
        message.setText(text);
    }

    /** Shows a caught exception, with its class name so the video can show which one was caught. */
    /**
     * Shows a caught exception: a plain title and the message first, and the exception's class name
     * in small grey text after it (so the custom exceptions are still visible when testing).
     */
    protected void showError(Exception e) {
        message.setForeground(Theme.ERROR);
        message.setText("<html><b>" + errorTitle(e) + ":</b> " + escape(e.getMessage())
                + " <font color='#64748d' size='-2'>" + e.getClass().getSimpleName() + "</font></html>");
    }

    /** A plain-language title for each exception the app throws. */
    public static String errorTitle(Exception e) {
        if (e instanceof pricehikealert.InvalidPriceException) {
            return "Please check the price";
        }
        if (e instanceof pricehikealert.InsufficientStockException) {
            return "Not enough stock";
        }
        if (e instanceof pricehikealert.PermissionDeniedException) {
            return "Owner only";
        }
        if (e instanceof pricehikealert.DuplicateIdException) {
            return "Already exists";
        }
        if (e instanceof pricehikealert.InvalidInputException) {
            return "Please check what you typed";
        }
        if (e instanceof java.io.IOException) {
            return "Could not save";
        }
        return "Something went wrong";
    }

    /** Makes text safe inside the HTML label (a product name could contain "<"). */
    private static String escape(String text) {
        return text == null ? "" : text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Shows a message and repaints it straight away, before a slow task such as the AI call. */
    protected void showBusy(String text) {
        message.setForeground(Theme.SLATE);
        message.setText(text);
        message.paintImmediately(message.getVisibleRect());
    }

    protected void clearMessage() {
        message.setText(" ");
    }

    // ---------- safe input: bad typing becomes InvalidInputException, never a crash ----------

    protected int readInt(JTextField f, String name) throws InvalidInputException {
        return Store.parseWholeNumber(name, f.getText());
    }

    protected double readDouble(JTextField f, String name) throws InvalidInputException {
        return Store.parseDecimal(name, f.getText());
    }

    // ---------- product and supplier drop-downs ("P001 - Milo 1kg") ----------

    protected void fillProducts(JComboBox<String> box) {
        Store store = app.getStore();
        box.removeAllItems();
        for (int i = 0; i < store.getProductCount(); i++) {
            Product p = store.getProducts()[i];
            box.addItem(p.getId() + " - " + p.getName());
        }
    }

    protected void fillSuppliers(JComboBox<String> box) {
        Store store = app.getStore();
        box.removeAllItems();
        for (int i = 0; i < store.getSupplierCount(); i++) {
            Supplier s = store.getSuppliers()[i];
            box.addItem(s.getId() + " - " + s.getName());
        }
    }

    /** Returns the ID part of the selected "ID - Name" item. */
    protected String selectedId(JComboBox<String> box, String name) throws InvalidInputException {
        Object selected = box.getSelectedItem();
        if (selected == null) {
            throw new InvalidInputException("Please choose a " + name + ".");
        }
        String text = selected.toString();
        int dash = text.indexOf(" - ");
        return (dash < 0) ? text : text.substring(0, dash);
    }
}
