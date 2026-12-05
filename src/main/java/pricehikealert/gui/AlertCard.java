package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import pricehikealert.AIServiceException;
import pricehikealert.CostAlert;
import pricehikealert.InvalidInputException;
import pricehikealert.ProfitAnalyzer;
import pricehikealert.PurchaseRecord;
import pricehikealert.Supplier;

/**
 * AlertCard - one price-hike alert on the home page: the cost trend line, the numbers Java
 * worked out, and the AI feature right on the card (draft a message to the supplier in the
 * language chosen once at the top of the home page; MainFrame keeps that choice). If the AI is unavailable, AIServiceException is caught and the card says so;
 * everything else keeps working.
 */
public class AlertCard extends RoundPanel implements ActionListener {

    /** Short names for NegotiationAssistant.LANGUAGES, in the same order (index is sent to the AI). */
    public static final String[] SHORT_LANGUAGES = {"Malay", "English", "Manglish"};

    private MainFrame app;
    private CostAlert alert;
    private JButton askButton = Theme.button(" ", true);
    private boolean asked = false;
    private JButton copyButton = Theme.button("Copy", false);
    private JLabel explainLabel = Theme.label(" ", Theme.BODY, Theme.INK);
    private JLabel messageLabel = Theme.label(" ", Theme.BODY, Theme.INK);
    private String messageText = "";
    private JLabel status = Theme.label(" ", Theme.SMALL, Theme.SLATE);
    private JPanel results = new JPanel();

    public AlertCard(MainFrame app, CostAlert alert) {
        super(Theme.CANVAS, Theme.HAIRLINE, 16);
        this.app = app;
        this.alert = alert;
        ProfitAnalyzer analyzer = app.getAnalyzer();
        String productId = alert.getProduct().getId();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Name, supplier and the rise badge
        PurchaseRecord latest = analyzer.getLatestPurchase(productId);
        Supplier supplier = (latest == null) ? null : app.getStore().findSupplier(latest.getSupplierId());
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel names = new JPanel(new GridLayout(0, 1));
        names.setOpaque(false);
        names.add(Theme.label(alert.getProduct().getName(), Theme.HEADING, Theme.INK));
        names.add(Theme.label("Latest delivery from " + (supplier == null ? "-" : supplier.getName()), Theme.SMALL, Theme.SLATE));
        top.add(names, BorderLayout.CENTER);
        RoundPanel badge = new RoundPanel(new FlowLayout(FlowLayout.CENTER, 8, 3), Theme.MINT, null, 12);
        badge.add(Theme.label(String.format("↗ +%.1f%%", alert.getIncreasePercent()), Theme.BOLD, Theme.WARNING));
        JPanel badgeHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeHolder.setOpaque(false);
        badgeHolder.add(badge);
        top.add(badgeHolder, BorderLayout.EAST);
        add(fullWidth(top));

        // Cost trend
        double[] trend = analyzer.getRecentCosts(productId, 6);
        add(fullWidth(new Sparkline(trend)));
        add(fullWidth(Theme.label("Last " + trend.length + " deliveries", Theme.SMALL, Theme.SLATE)));

        // Facts
        String margin;
        try {
            margin = String.format("%.1f%%", analyzer.getMarginPercent(alert.getProduct()));
        } catch (InvalidInputException e) {
            margin = "-";
        }
        PurchaseRecord cheapest = analyzer.getCheapestLatestPrice(productId);
        String cheapestText = "";
        if (cheapest != null) {
            Supplier s = app.getStore().findSupplier(cheapest.getSupplierId());
            cheapestText = String.format("<html>RM%.2f<br><font color='#64748d'>%s</font></html>", cheapest.getUnitCost(),
                    (s == null) ? cheapest.getSupplierId() : s.getName());
        }
        JPanel facts = new JPanel(new GridLayout(2, 2, 16, 10));
        facts.setOpaque(false);
        facts.setBorder(BorderFactory.createEmptyBorder(10, 0, 12, 0));
        facts.add(fact("COST", String.format("RM%.2f → RM%.2f", alert.getPreviousAverageCost(), alert.getLatestCost()), false));
        facts.add(fact("EXTRA PAID", String.format("RM%.2f", analyzer.getExtraCost(alert)), true));
        facts.add(fact("MARGIN NOW", margin, false));
        if (cheapest != null) { // only shown when two or more suppliers sell this product
            facts.add(fact("CHEAPEST LATEST", cheapestText, false));
        }
        add(fullWidth(facts));

        // AI button; the language is chosen once at the top of the page (MainFrame keeps it)
        updateLanguage();
        add(fullWidth(askButton));
        add(fullWidth(status));
        askButton.addActionListener(this);
        copyButton.addActionListener(this);

        // AI results (hidden until there is a reply)
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setOpaque(false);
        results.add(fullWidth(Theme.label("What happened", Theme.SMALL_BOLD, Theme.SLATE)));
        explainLabel.setBorder(BorderFactory.createEmptyBorder(2, 0, 10, 0));
        results.add(fullWidth(explainLabel));
        JPanel messageHead = new JPanel(new BorderLayout());
        messageHead.setOpaque(false);
        messageHead.add(Theme.label("Message for the supplier", Theme.SMALL_BOLD, Theme.SLATE), BorderLayout.WEST);
        messageHead.add(copyButton, BorderLayout.EAST);
        results.add(fullWidth(messageHead));
        RoundPanel bubble = new RoundPanel(new BorderLayout(), Theme.BUBBLE, null, 12);
        bubble.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        bubble.add(messageLabel, BorderLayout.CENTER);
        results.add(fullWidth(bubble));
        results.setVisible(false);
        add(fullWidth(results));
    }

    /** Turns plain text into label HTML that wraps inside the card (text is escaped first). */
    private String wrap(String text) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return "<html><div style='width:280px'>" + safe + "</div></html>";
    }

    /** One small label above a bold value. */
    private JPanel fact(String name, String value, boolean highlight) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Theme.label(name, Theme.SMALL_BOLD, Theme.SLATE), BorderLayout.NORTH);
        JLabel v = Theme.label(value, Theme.BOLD, highlight ? Theme.WARNING : Theme.INK);
        v.setVerticalAlignment(JLabel.TOP);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    /** Lets a component stretch across the card inside the BoxLayout. */
    private JComponent fullWidth(JComponent c) {
        c.setAlignmentX(0);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == copyButton) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(messageText), null);
            status.setForeground(Theme.SUCCESS);
            status.setText("Copied. Paste it into WhatsApp.");
            return;
        }
        askButton.setText("Asking the AI...");
        askButton.setEnabled(false);
        askButton.paintImmediately(askButton.getVisibleRect());
        try {
            String[] reply = app.getAssistant().explain(alert, app.getMessageLanguage(), app.getUser());
            explainLabel.setText(wrap(reply[0]));
            messageText = reply[1];
            messageLabel.setText(wrap(reply[1]));
            results.setVisible(true);
            status.setForeground(Theme.SUCCESS);
            status.setText("Done. This reply was saved to ai_log.txt.");
            asked = true; // only a real reply turns the button into "Draft again"
        } catch (AIServiceException ex) {
            // AI is off or failed: show a ready-made message with the same numbers, so there is still something to send
            try {
                messageText = app.getAssistant().buildTemplateMessage(alert, app.getMessageLanguage());
                explainLabel.setText(wrap("AI is off right now, so here is a ready message you can edit."));
                messageLabel.setText(wrap(messageText));
                results.setVisible(true);
            } catch (InvalidInputException ignored) {
                results.setVisible(false);
            }
            status.setForeground(Theme.WARNING);
            status.setText(wrap("AIServiceException caught: " + ex.getMessage()
                    + " Alerts, reports and pricing simulation still work without AI."));
        } catch (InvalidInputException ex) {
            results.setVisible(false);
            status.setForeground(Theme.ERROR);
            status.setText(wrap("InvalidInputException: " + ex.getMessage()));
        }
        updateLanguage();
        askButton.setEnabled(true);
        // let the card grow to fit the reply
        status.setMaximumSize(new Dimension(Integer.MAX_VALUE, status.getPreferredSize().height));
        explainLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        messageLabel.getParent().setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        results.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        revalidate();
        repaint();
    }

    /** Shows the chosen message language on the AI button, e.g. "Draft message in Malay". */
    public void updateLanguage() {
        askButton.setText((asked ? "Draft again in " : "Draft message in ") + SHORT_LANGUAGES[app.getMessageLanguage()]);
    }
}
