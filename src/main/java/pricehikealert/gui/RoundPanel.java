package pricehikealert.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * RoundPanel - a panel with rounded corners: used for cards, stat tiles and badges.
 * It overrides paintComponent to draw its own rounded background and outline.
 */
public class RoundPanel extends JPanel {

    private Color fill;
    private Color edge;
    private int radius;

    public RoundPanel(Color fill, Color edge, int radius) {
        this.fill = fill;
        this.edge = edge;
        this.radius = radius;
        setOpaque(false);
    }

    public RoundPanel(LayoutManager layout, Color fill, Color edge, int radius) {
        this(fill, edge, radius);
        setLayout(layout);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        paintBackground(g2);
        if (edge != null) {
            g2.setColor(edge);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    /** Fills the rounded background. MeshPanel overrides this to paint a gradient instead. */
    protected void paintBackground(Graphics2D g2) {
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
    }

    protected int getRadius() {
        return radius;
    }
}
