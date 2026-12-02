package pricehikealert.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Sparkline - a small line chart of a product's recent purchase costs (oldest on the left).
 * It only draws the values ProfitAnalyzer.getRecentCosts() gives it; it calculates nothing else.
 */
public class Sparkline extends JComponent {

    private double[] values;

    public Sparkline(double[] values) {
        this.values = values;
        setPreferredSize(new Dimension(300, 60));
        setMinimumSize(new Dimension(100, 60));
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (values.length < 2) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int pad = 6;
        double min = values[0];
        double max = values[0];
        for (int i = 1; i < values.length; i++) {
            min = Math.min(min, values[i]);
            max = Math.max(max, values[i]);
        }
        double span = (max - min == 0) ? 1 : max - min;

        int[] xs = new int[values.length];
        int[] ys = new int[values.length];
        for (int i = 0; i < values.length; i++) {
            xs[i] = pad + i * (w - 2 * pad) / (values.length - 1);
            ys[i] = (int) (h - pad - (values[i] - min) / span * (h - 2 * pad));
        }

        // soft orange area under the line
        Polygon area = new Polygon();
        area.addPoint(xs[0], h);
        for (int i = 0; i < values.length; i++) {
            area.addPoint(xs[i], ys[i]);
        }
        area.addPoint(xs[values.length - 1], h);
        g2.setPaint(new GradientPaint(0, 0, new Color(240, 84, 45, 70), 0, h, new Color(240, 84, 45, 0)));
        g2.fill(area);

        g2.setColor(Theme.ORANGE);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawPolyline(xs, ys, values.length);
        int last = values.length - 1;
        g2.setColor(Color.WHITE);
        g2.fillOval(xs[last] - 6, ys[last] - 6, 12, 12);
        g2.setColor(Theme.ORANGE);
        g2.fillOval(xs[last] - 4, ys[last] - 4, 8, 8);
        g2.dispose();
    }
}
