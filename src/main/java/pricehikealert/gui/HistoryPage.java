package pricehikealert.gui;

import java.awt.event.ActionEvent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import pricehikealert.HistoryRecord;
import pricehikealert.PermissionDeniedException;

/**
 * HistoryPage - who logged in and who changed what, newest first (menu item 12, Owner only).
 * Store writes every line; this page only lists them, so the Owner can see who keyed in a wrong delivery or price.
 */
public class HistoryPage extends Page {

    private DefaultTableModel model = new DefaultTableModel(new String[] {"Time", "User", "What was done"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(model);

    public HistoryPage(MainFrame app) {
        super(app, "History", "Every login and change, newest first.");
        Theme.styleTable(table);
        Theme.columnWidths(table, new int[] {130, 80, 540});
        body.add(new JScrollPane(table));
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        try {
            HistoryRecord[] history = app.getStore().getHistory(app.getUser());
            for (int i = 0; i < history.length; i++) {
                model.addRow(new Object[] {history[i].getTime(), history[i].getUsername(), history[i].getAction()});
            }
            if (history.length == 0) {
                showWarning("No history yet.");
            } else {
                clearMessage();
            }
        } catch (PermissionDeniedException e) {
            showError(e);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        refresh();
    }
}
