package pricehikealert.gui;

import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

/**
 * MeshPanel - the dark navy panel (login side and the home figure), flat navy like the
 * web sidebar (yellow is kept for what is selected). Overrides RoundPanel.paintBackground.
 */
public class MeshPanel extends RoundPanel {

    public MeshPanel() {
        super(Theme.INK, null, 22);
    }

    @Override
    protected void paintBackground(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        Shape shape = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, getRadius() * 2, getRadius() * 2);
        g2.setClip(shape);
        g2.setColor(Theme.INK);
        g2.fill(shape);
    }
}
