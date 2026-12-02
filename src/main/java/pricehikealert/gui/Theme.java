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
 * Theme - the colours and fonts of the whole GUI (the "Mesh" design in DESIGN.md:
 * deep navy ink, orange accent, soft grey page, white cards), plus small helpers that
 * style buttons, labels and tables the same way everywhere. The web page uses the same colours.
 */
public class Theme {

    public static final Color CANVAS = new Color(0xffffff);     // cards, header, sidebar
    public static final Color SURFACE = new Color(0xf6f9fc);    // page background
    public static final Color HAIRLINE = new Color(0xe3e8ee);
    public static final Color INK = new Color(0x0d253d);        // main text, dark hero
    public static final Color SLATE = new Color(0x64748d);      // secondary text
    public static final Color STONE = new Color(0x9aa8ba);      // locked / disabled
    public static final Color PRIMARY = new Color(0xc73a16);    // buttons (white text is readable on it)
    public static final Color ORANGE = new Color(0xf0542d);     // lines and dots only
    public static final Color MINT = new Color(0xfff1ec);       // soft orange: selection and active menu
    public static final Color WARNING = new Color(0xb93814);
    public static final Color ERROR = new Color(0xc4183c);
    public static final Color SUCCESS = new Color(0x0a7a52);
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
        UIManager.put("ComboBox.selectionBackground", MINT);
        UIManager.put("ComboBox.selectionForeground", INK);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(HAIRLINE));
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xc9d6e4)), BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        UIManager.put("PasswordField.border", UIManager.get("TextField.border"));
    }

    /** A rounded pill button: orange with white text if primary, otherwise white with a grey edge. */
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
        RoundPanel p = new RoundPanel(CANVAS, HAIRLINE, 16);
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
        table.setSelectionBackground(MINT);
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
