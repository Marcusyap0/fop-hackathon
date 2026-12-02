package pricehikealert.gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;

/**
 * MeshPanel - the dark navy "hero" card with soft orange and pink glows,
 * the same look as the top of the web page. Overrides RoundPanel.paintBackground.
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
        glow(g2, w, 0, Math.max(w, h) * 0.75f, new Color(240, 84, 45, 210));
        glow(g2, 0, h, Math.max(w, h) * 0.55f, new Color(234, 34, 97, 140));
        glow(g2, w * 0.7f, h * 1.1f, Math.max(w, h) * 0.45f, new Color(249, 107, 238, 90));
    }

    /** Paints one round glow that fades from the colour to transparent. */
    private void glow(Graphics2D g2, float x, float y, float radius, Color color) {
        Color clear = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(x, y), radius,
                new float[] {0f, 1f}, new Color[] {color, clear}));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
