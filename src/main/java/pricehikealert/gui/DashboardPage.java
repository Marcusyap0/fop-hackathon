package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import pricehikealert.CostAlert;
import pricehikealert.Product;
import pricehikealert.ProfitAnalyzer;
import pricehikealert.Store;

/**
 * DashboardPage - the home page after login.
 * Owner: the extra money paid because of price hikes, three counts, and one AlertCard per alert.
 * Staff: total stock, products running low, and shortcuts to record a purchase or sale.
 * Every number comes from ProfitAnalyzer; this page only lays them out.
 */
public class DashboardPage extends Page {

    private WidthPanel content = new WidthPanel();
    private int nextRow = 0;
    private JButton buyButton = Theme.button("+  Record a purchase", true);
    private JButton sellButton = Theme.button("Record a sale", false);
    // One language switch for every alert card (Malay | English | Manglish)
    private JButton[] languageButtons = new JButton[AlertCard.SHORT_LANGUAGES.length];
    private AlertCard[] cards = new AlertCard[0];

    public DashboardPage(MainFrame app) {
        super(app, "Home", app.getUser().canManagePricing()
                ? "Where supplier price hikes are costing you money right now."
                : "Today's stock. Record every delivery and sale so the numbers stay right.");
        content.setLayout(new GridBagLayout());
        content.setOpaque(false);
        JScrollPane scroll = new JScrollPane(content, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        body.add(scroll, BorderLayout.CENTER);
        buyButton.addActionListener(this);
        sellButton.addActionListener(this);
        for (int i = 0; i < languageButtons.length; i++) {
            languageButtons[i] = Theme.button(AlertCard.SHORT_LANGUAGES[i], false);
            languageButtons[i].addActionListener(this);
        }
    }

    @Override
    public void refresh() {
        content.removeAll();
        nextRow = 0;
        if (app.getUser().canManagePricing()) {
            buildOwner();
        } else {
            buildStaff();
        }
        content.revalidate();
        content.repaint();
        clearMessage();
    }

    private void buildOwner() {
        ProfitAnalyzer analyzer = app.getAnalyzer();
        Store store = app.getStore();
        CostAlert[] alerts = analyzer.getAllAlerts();

        MeshPanel hero = hero("EXTRA PAID BECAUSE OF PRICE HIKES",
                String.format("RM%.2f", analyzer.getTotalExtraCost()),
                "On the latest delivery of " + alerts.length + (alerts.length == 1 ? " product" : " products")
                        + ", compared with the deliveries before it.");
        addBlock(hero);

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(14, 0, 4, 0));
        stats.add(stat(alerts.length, "Price hikes", alerts.length > 0 ? Theme.WARNING : Theme.INK));
        int below = analyzer.countBelowTarget();
        stats.add(stat(below, "Below " + percent(store.getTargetMarginPercent()) + " target", below > 0 ? Theme.WARNING : Theme.INK));
        int low = analyzer.countLowStock();
        stats.add(stat(low, "Low stock", low > 0 ? Theme.ERROR : Theme.INK));
        addBlock(stats);

        JPanel head = section("Needs attention", alerts.length + (alerts.length == 1 ? " alert" : " alerts"));
        if (alerts.length > 0) {
            JPanel switcher = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            switcher.setOpaque(false);
            switcher.add(Theme.label("Message language", Theme.SMALL_BOLD, Theme.SLATE));
            for (int i = 0; i < languageButtons.length; i++) {
                switcher.add(languageButtons[i]);
            }
            head.add(switcher, BorderLayout.EAST);
            showLanguage();
        }
        addBlock(head);
        if (alerts.length == 0) {
            addBlock(emptyCard("No price hikes right now",
                    "Every latest delivery is within " + percent(store.getAlertThresholdPercent()) + " of the ones before it."));
            return;
        }
        JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
        grid.setOpaque(false);
        cards = new AlertCard[alerts.length];
        for (int i = 0; i < alerts.length; i++) {
            cards[i] = new AlertCard(app, alerts[i]);
            grid.add(cards[i]);
        }
        addBlock(grid);
    }

    private void buildStaff() {
        ProfitAnalyzer analyzer = app.getAnalyzer();
        Store store = app.getStore();
        addBlock(hero("STOCK IN THE SHOP", analyzer.getTotalStock() + " units",
                "Across " + store.getProductCount() + " products."));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        actions.add(buyButton);
        actions.add(javax.swing.Box.createHorizontalStrut(10));
        actions.add(sellButton);
        addBlock(actions);

        addBlock(section("Running low", ProfitAnalyzer.LOW_STOCK_LEVEL + " or fewer left"));
        RoundPanel list = Theme.card();
        list.setLayout(new GridLayout(0, 1, 0, 10));
        int count = 0;
        for (int i = 0; i < store.getProductCount(); i++) {
            Product p = store.getProducts()[i];
            if (analyzer.isLowStock(p)) {
                JPanel row = new JPanel(new BorderLayout());
                row.setOpaque(false);
                row.add(Theme.label("<html><b>" + p.getName() + "</b><br><font color='#64748d'>" + p.getId()
                        + String.format(" · Sells at RM%.2f", p.getSellingPrice()) + "</font></html>", Theme.BODY, Theme.INK),
                        BorderLayout.CENTER);
                row.add(Theme.label(p.getStock() + " left", Theme.BOLD, Theme.ERROR), BorderLayout.EAST);
                list.add(row);
                count++;
            }
        }
        if (count == 0) {
            addBlock(emptyCard("Nothing is running low", "Every product has more than " + ProfitAnalyzer.LOW_STOCK_LEVEL + " units."));
        } else {
            addBlock(list);
        }
    }

    // ---------- small building blocks ----------

    /** Adds a block under the previous one, stretched to full width (grows if a card grows). */
    private void addBlock(JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = nextRow;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTH;
        content.add(c, g);
        nextRow++;
    }

    private MeshPanel hero(String eyebrow, String big, String sub) {
        MeshPanel hero = new MeshPanel();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(BorderFactory.createEmptyBorder(22, 26, 24, 26));
        hero.add(Theme.label(eyebrow, Theme.SMALL_BOLD, new Color(255, 255, 255, 210)));
        JLabel bigLabel = Theme.label(big, Theme.BIG, Color.WHITE);
        hero.add(bigLabel);
        hero.add(Theme.label(sub, Theme.BODY, new Color(255, 255, 255, 220)));
        return hero;
    }

    private RoundPanel stat(int value, String label, Color color) {
        RoundPanel tile = new RoundPanel(new GridLayout(2, 1), Theme.CANVAS, Theme.HAIRLINE, 16);
        tile.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        tile.add(Theme.label("" + value, Theme.STAT, color));
        tile.add(Theme.label(label, Theme.BODY, Theme.SLATE));
        return tile;
    }

    private JPanel section(String title, String note) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(20, 2, 10, 2));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(Theme.label(title, Theme.HEADING, Theme.INK));
        left.add(Theme.label(note, Theme.SMALL, Theme.SLATE));
        p.add(left, BorderLayout.WEST);
        return p;
    }

    private RoundPanel emptyCard(String title, String text) {
        RoundPanel card = Theme.card();
        card.setLayout(new GridLayout(2, 1));
        card.add(Theme.label(title, Theme.BOLD, Theme.INK));
        card.add(Theme.label(text, Theme.BODY, Theme.SLATE));
        return card;
    }

    /** Shows 20.0 as "20%" and 12.5 as "12.5%". */
    private String percent(double value) {
        return (value == Math.floor(value)) ? String.format("%.0f%%", value) : String.format("%.1f%%", value);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        for (int i = 0; i < languageButtons.length; i++) {
            if (e.getSource() == languageButtons[i]) {
                app.setMessageLanguage(i);
                showLanguage();
                for (int c = 0; c < cards.length; c++) {
                    cards[c].updateLanguage();
                }
                return;
            }
        }
        app.openRecord(e.getSource() == buyButton);
    }

    /** Fills the chosen language button navy so the choice is easy to see. */
    private void showLanguage() {
        for (int i = 0; i < languageButtons.length; i++) {
            boolean on = i == app.getMessageLanguage();
            languageButtons[i].setBackground(on ? Theme.INK : Theme.CANVAS);
            languageButtons[i].setForeground(on ? Color.WHITE : Theme.INK);
        }
    }
}
