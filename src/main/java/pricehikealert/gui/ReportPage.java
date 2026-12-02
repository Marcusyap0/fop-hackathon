package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * ReportPage - shows the profit report built by ReportGenerator (menu item 9, Owner only)
 * and saves it to reports/profit_report.txt.
 */
public class ReportPage extends Page {

    private JTextArea area = Theme.textArea(Theme.MONO, 20);

    public ReportPage(MainFrame app) {
        super(app, "Profit report", "Margin = (selling price - latest cost) / selling price. \"!\" marks products below target.");
        area.setLineWrap(false);
        addButton("Save report to file");
        body.add(new JScrollPane(area));
    }

    @Override
    public void refresh() {
        area.setText(app.getReports().buildProfitReport());
        area.setCaretPosition(0);
        clearMessage();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            refresh();
            showSuccess("Saved to " + app.getReports().saveProfitReport());
        } catch (IOException ex) {
            showError(ex);
        }
    }
}
