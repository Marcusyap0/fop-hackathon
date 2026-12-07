package pricehikealert.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.UIManager;

/**
 * Theme - the colours and fonts of the whole GUI (the "route map" look in DESIGN.md, same as
 * the web page): a navy sidebar, white pages, yellow only for what is selected, red only for
 * a price rise. Plus small helpers that style buttons, labels and tables the same way everywhere.
 */
public class Theme {

    public static final Color CANVAS = new Color(0xffffff);     // cards and header
    public static final Color SURFACE = new Color(0xf3f5f8);    // page background
    public static final Color HAIRLINE = new Color(0xe2e6ed);
    public static final Color INK = new Color(0x13203b);        // navy: main text, sidebar, dark panels
    public static final Color INK_2 = new Color(0x1f2f52);      // a lighter navy for things on the sidebar
    public static final Color ON_INK = new Color(0xc3cbdb);     // quiet text on navy
    public static final Color SLATE = new Color(0x5b6579);      // secondary text
    public static final Color STONE = new Color(0x7f8aa3);      // locked / disabled
    public static final Color PRIMARY = INK;                    // main buttons are navy with white text
    public static final Color YELLOW = new Color(0xffc72c);     // signage yellow: only what is selected
    public static final Color SELECT = new Color(0xfff8e0);     // soft yellow: selected rows
    public static final Color RED = new Color(0xc8281e);        // only a price rise and what it cost
    public static final Color RED_SOFT = new Color(0xfdecea);
    public static final Color RED_ON_INK = new Color(0xff5a4e); // red that reads on navy
    public static final Color AMBER = new Color(0x9a4f00);      // low stock, warnings
    public static final Color WARNING = AMBER;
    public static final Color ERROR = RED;
    public static final Color SUCCESS = new Color(0x15734a);
    public static final Color BUBBLE = new Color(0xdcf8c6);     // WhatsApp-style message bubble

    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font TITLE = new Font("SansSerif", Font.PLAIN, 26);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 17);
    public static final Font BIG = new Font("SansSerif", Font.PLAIN, 48);
    public static final Font STAT = new Font("SansSerif", Font.PLAIN, 30);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font("SansSerif", Font.BOLD, 12);
    public static final Font MONO = new Font("Monospaced", Font.PLAIN, 13);

    /** Uses Java's cross-platform look so our colours show the same on Mac and Windows. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // keep the default look if this fails; the program still works
        }
        UIManager.put("Label.font", BODY);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("ComboBox.background", CANVAS);
        UIManager.put("ComboBox.selectionBackground", SELECT);
        UIManager.put("ComboBox.selectionForeground", INK);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(HAIRLINE));
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xc5ccd8)), BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        UIManager.put("PasswordField.border", UIManager.get("TextField.border"));
    }

    /** A rounded button: navy with white text if primary, otherwise white with a grey edge. */
    public static JButton button(String text, boolean primary) {
        RoundButton b = new RoundButton(text);
        b.setFont(BOLD);
        b.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        if (primary) {
            b.setBackground(PRIMARY);
            b.setForeground(Color.WHITE);
        } else {
            b.setBackground(CANVAS);
            b.setForeground(INK);
            b.setEdge(HAIRLINE);
        }
        return b;
    }

    /** A label with the given font and colour. */
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** A white rounded card with a thin border and inner padding. */
    public static RoundPanel card() {
        RoundPanel p = new RoundPanel(CANVAS, HAIRLINE, 10);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return p;
    }

    /** Makes a table read-only and easy to read. */
    public static void styleTable(JTable table) {
        table.setDefaultEditor(Object.class, null); // read-only: no cell editing
        table.setFont(BODY);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(HAIRLINE);
        table.setSelectionBackground(SELECT);
        table.setSelectionForeground(INK);
        table.getTableHeader().setFont(SMALL_BOLD);
        table.getTableHeader().setForeground(SLATE);
        table.getTableHeader().setBackground(CANVAS);
        table.setFillsViewportHeight(true);
    }

    /** Sets the starting width of each table column, in pixels. */
    public static void columnWidths(JTable table, int[] widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** A read-only text area for reports and AI replies. */
    public static JTextArea textArea(Font font, int rows) {
        JTextArea area = new JTextArea(rows, 60);
        area.setFont(font);
        area.setForeground(INK);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(CANVAS);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        area.setMinimumSize(new Dimension(200, 60));
        return area;
    }
}
