package pricehikealert.gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import pricehikealert.ReportGenerator;

/**
 * ReportPage - the profit report built by ReportGenerator (menu item 9, Owner only), shown as a table
 * with one row per product, and saved as text to reports/profit_report.txt.
 */
public class ReportPage extends Page {

    private DefaultTableModel model = new DefaultTableModel(new String[] {"ID", "Product", "Price (RM)", "Cost (RM)",
        "Margin", "Sold", "Revenue (RM)", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(model);

    public ReportPage(MainFrame app) {
        super(app, "Profit report", "Margin = (selling price - latest cost) / selling price.");
        Theme.styleTable(table);
        Theme.columnWidths(table, new int[] {50, 240, 80, 80, 70, 50, 100, 110});
        addButton("Save report to file");
        body.add(new JScrollPane(table));
    }

    @Override
    public void refresh() {
        ReportGenerator reports = app.getReports();
        String[][] rows = reports.getProfitRows();
        model.setRowCount(0);
        for (int i = 0; i < rows.length; i++) {
            model.addRow(new Object[] {rows[i][0], rows[i][1], rows[i][2], rows[i][3], rows[i][4], rows[i][5], rows[i][6],
                rows[i][7].equals("yes") ? "Below target" : "On target"});
        }
        showWarningOrClear(reports.countBelowTarget(rows), rows.length);
    }

    /** The summary line under the title: how many products are below the target margin. */
    private void showWarningOrClear(int below, int total) {
        String text = below + " of " + total + " products are below the "
                + String.format("%.1f%%", app.getStore().getTargetMarginPercent()) + " target margin.";
        if (below > 0) {
            showWarning(text);
        } else {
            showSuccess(text);
        }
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
