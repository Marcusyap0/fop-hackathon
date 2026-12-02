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
 * Theme - the colours and fonts of the whole GUI (taken from the "paper" design in DESIGN.md),
 * plus small helpers that style buttons, labels and tables the same way everywhere.
 */
public class Theme {

    public static final Color CANVAS = new Color(0xffffff);
    public static final Color SURFACE = new Color(0xf6f5f4);
    public static final Color HAIRLINE = new Color(0xe5e3df);
    public static final Color INK = new Color(0x1a1a1a);
    public static final Color SLATE = new Color(0x5d5b54);
    public static final Color STONE = new Color(0xa4a097);
    public static final Color PRIMARY = new Color(0x1f8a5b);
    public static final Color MINT = new Color(0xd9f3e1);
    public static final Color PEACH = new Color(0xffe8d4);
    public static final Color WARNING = new Color(0xdd5b00);
    public static final Color ERROR = new Color(0xe03131);

    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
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
        UIManager.put("OptionPane.messageFont", BODY);
    }

    /** A flat button: green with white text if primary, otherwise light grey. */
    public static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        if (primary) {
            b.setBackground(PRIMARY);
            b.setForeground(Color.WHITE);
        } else {
            b.setBackground(SURFACE);
            b.setForeground(INK);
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

    /** Makes a table read-only and easy to read. */
    public static void styleTable(JTable table) {
        table.setDefaultEditor(Object.class, null); // read-only: no cell editing
        table.setFont(BODY);
        table.setRowHeight(28);
        table.setGridColor(HAIRLINE);
        table.setSelectionBackground(MINT);
        table.setSelectionForeground(INK);
        table.getTableHeader().setFont(BOLD);
        table.getTableHeader().setBackground(SURFACE);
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
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(SURFACE);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        area.setMinimumSize(new Dimension(200, 60));
        return area;
    }
}
