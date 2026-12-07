package pricehikealert.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Sparkline - a product's recent purchase costs drawn as a route (oldest on the left):
 * each delivery is a stop on a navy line, and the last leg turns red when it went up.
 * It only draws the values ProfitAnalyzer.getRecentCosts() gives it; it calculates nothing else.
 */
public class Sparkline extends JComponent {

    private double[] values;

    public Sparkline(double[] values) {
        this.values = values;
        setPreferredSize(new Dimension(300, 64));
        setMinimumSize(new Dimension(100, 64));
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
        int pad = 10;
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
        int last = values.length - 1;
        boolean rose = values[last] > values[last - 1];

        // the route: navy up to the stop before the latest, then the last leg (red if it went up)
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.INK);
        g2.drawPolyline(xs, ys, last);
        g2.setColor(rose ? Theme.RED : Theme.INK);
        g2.drawLine(xs[last - 1], ys[last - 1], xs[last], ys[last]);

        // the stops: white rings, the latest one bigger
        g2.setStroke(new BasicStroke(3f));
        for (int i = 0; i <= last; i++) {
            int r = (i == last) ? 7 : 5;
            g2.setColor(Color.WHITE);
            g2.fillOval(xs[i] - r, ys[i] - r, 2 * r, 2 * r);
            g2.setColor(i == last && rose ? Theme.RED : Theme.INK);
            g2.drawOval(xs[i] - r, ys[i] - r, 2 * r, 2 * r);
        }
        g2.dispose();
    }
}
