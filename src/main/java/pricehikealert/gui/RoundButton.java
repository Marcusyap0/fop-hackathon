package pricehikealert.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/**
 * RoundButton - a JButton drawn as a rounded pill. It overrides paintComponent to fill
 * the rounded shape itself (a little darker while pressed), then lets JButton draw the text.
 */
public class RoundButton extends JButton {

    private Color edge = null;

    public RoundButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Sets an outline colour (null = no outline). */
    public void setEdge(Color edge) {
        this.edge = edge;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fill = getBackground();
        if (getModel().isPressed()) {
            fill = fill.darker();
        } else if (getModel().isRollover()) {
            fill = blend(fill, Color.BLACK, 0.08);
        }
        int arc = getHeight();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        if (edge != null) {
            g2.setColor(edge);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    /** Mixes colour a with colour b; amount 0 = all a, 1 = all b. */
    private static Color blend(Color a, Color b, double amount) {
        int r = (int) (a.getRed() * (1 - amount) + b.getRed() * amount);
        int gr = (int) (a.getGreen() * (1 - amount) + b.getGreen() * amount);
        int bl = (int) (a.getBlue() * (1 - amount) + b.getBlue() * amount);
        return new Color(r, gr, bl);
    }
}
