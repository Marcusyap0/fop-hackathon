package pricehikealert.gui;

import java.awt.BorderLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import pricehikealert.AIServiceException;
import pricehikealert.CostAlert;
import pricehikealert.InvalidInputException;
import pricehikealert.NegotiationAssistant;

/**
 * AIPage - the AI feature (menu item 11, Owner only). The owner picks an alert and a language;
 * NegotiationAssistant sends Java's numbers to the AI and returns an explanation and a
 * message for the supplier. If the AI is unavailable, AIServiceException is caught and
 * a fallback message is shown; the rest of the program keeps working.
 */
public class AIPage extends Page {

    private CostAlert[] alerts = new CostAlert[0];
    private JComboBox<String> alertBox = new JComboBox<String>();
    private JComboBox<String> languageBox = new JComboBox<String>(NegotiationAssistant.LANGUAGES);
    private JButton askButton;
    private JButton copyButton = Theme.button("Copy message", false);
    private JTextArea explainArea = Theme.textArea(Theme.BODY, 5);
    private JTextArea messageArea = Theme.textArea(Theme.BODY, 6);

    public AIPage(MainFrame app) {
        super(app, "Ask AI about an alert",
                "Java works out the numbers; the AI explains them and drafts a message to the supplier.");
        addRow("Price-hike alert", alertBox);
        addRow("Message language", languageBox);
        askButton = addButton("Ask AI");

        JPanel results = new JPanel();
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setOpaque(false);
        results.add(leftAligned(Theme.label("What happened", Theme.BOLD, Theme.INK)));
        results.add(leftAligned(new JScrollPane(explainArea)));
        JPanel messageHeader = new JPanel(new BorderLayout());
        messageHeader.setOpaque(false);
        messageHeader.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 44));
        messageHeader.add(Theme.label("Message for your supplier", Theme.BOLD, Theme.INK), BorderLayout.WEST);
        messageHeader.add(copyButton, BorderLayout.EAST);
        results.add(leftAligned(messageHeader));
        results.add(leftAligned(new JScrollPane(messageArea)));
        copyButton.addActionListener(this);
        body.add(results, BorderLayout.CENTER);
    }

    /** Lines a component up on the left inside the results column. */
    private javax.swing.JComponent leftAligned(javax.swing.JComponent c) {
        c.setAlignmentX(0);
        return c;
    }

    @Override
    public void refresh() {
        alerts = app.getAnalyzer().getAllAlerts();
        alertBox.removeAllItems();
        for (int i = 0; i < alerts.length; i++) {
            alertBox.addItem(String.format("%s (+%.1f%%)", alerts[i].getProduct().getName(), alerts[i].getIncreasePercent()));
        }
        if (alerts.length == 0) {
            showSuccess("No price-hike alerts right now, so there is nothing to ask about.");
        } else {
            clearMessage();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == copyButton) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(messageArea.getText()), null);
            showSuccess("Message copied. Paste it into WhatsApp.");
            return;
        }
        if (e.getSource() != askButton) {
            return;
        }
        try {
            int index = alertBox.getSelectedIndex();
            if (index < 0) {
                throw new InvalidInputException("There is no alert to ask about.");
            }
            showBusy("Asking the AI... (this can take a few seconds)");
            String[] reply = app.getAssistant().explain(alerts[index], languageBox.getSelectedIndex(), app.getUser());
            explainArea.setText(reply[0]);
            messageArea.setText(reply[1]);
            showSuccess("Done. This reply was saved to ai_log.txt.");
        } catch (AIServiceException ex) {
            explainArea.setText("AI is not available right now: " + ex.getMessage());
            messageArea.setText("");
            showWarning("AIServiceException caught. Alerts, reports and pricing simulation still work without AI.");
        } catch (InvalidInputException ex) {
            showError(ex);
        }
    }
}
