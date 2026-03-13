

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class GaugePanel extends JPanel {

    private double value;
    private double minVal;
    private double maxVal;
    private String label;
    private String unit;
    private Color lowColor;
    private Color midColor;
    private Color highColor;
    private double warnThreshold;
    private double critThreshold;

    private static final Color BG_GAUGE   = new Color(22, 22, 38);
    private static final Color ARC_BG     = new Color(45, 45, 65);
    private static final Color TEXT_MAIN  = new Color(230, 230, 255);
    private static final Color TEXT_DIM   = new Color(140, 140, 170);
    private static final int   ARC_START  = 220;
    private static final int   ARC_SPAN   = 260;

    public GaugePanel(String label, String unit, double minVal, double maxVal,
                      double warnThreshold, double critThreshold,
                      Color lowColor, Color midColor, Color highColor) {
        this.label          = label;
        this.unit           = unit;
        this.minVal         = minVal;
        this.maxVal         = maxVal;
        this.warnThreshold  = warnThreshold;
        this.critThreshold  = critThreshold;
        this.lowColor       = lowColor;
        this.midColor       = midColor;
        this.highColor      = highColor;
        this.value          = minVal;
        setBackground(BG_GAUGE);
        setPreferredSize(new Dimension(200, 200));
    }

    public void setValue(double value) {
        this.value = Math.max(minVal, Math.min(maxVal, value));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w   = getWidth();
        int h   = getHeight();
        int cx  = w / 2;
        int cy  = h / 2 + 10;
        int r   = Math.min(w, h) / 2 - 18;
        int arc = 14;

        g2.setColor(ARC_BG);
        g2.setStroke(new BasicStroke(arc, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2,
                ARC_START, -ARC_SPAN, Arc2D.OPEN));

        double ratio = (value - minVal) / (maxVal - minVal);
        ratio = Math.max(0, Math.min(1, ratio));
        int filled = (int)(ARC_SPAN * ratio);

        Color arcColor = interpolateColor(ratio);
        g2.setColor(arcColor);
        g2.setStroke(new BasicStroke(arc, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2,
                ARC_START, -filled, Arc2D.OPEN));

        g2.setColor(TEXT_MAIN);
        String valStr = String.format("%.1f", value);
        Font valFont  = new Font("Monospaced", Font.BOLD, 22);
        g2.setFont(valFont);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(valStr, cx - fm.stringWidth(valStr) / 2, cy + 8);

        g2.setColor(TEXT_DIM);
        Font unitFont = new Font("SansSerif", Font.PLAIN, 11);
        g2.setFont(unitFont);
        FontMetrics ufm = g2.getFontMetrics();
        g2.drawString(unit, cx - ufm.stringWidth(unit) / 2, cy + 24);

        g2.setColor(TEXT_MAIN);
        Font labelFont = new Font("SansSerif", Font.BOLD, 12);
        g2.setFont(labelFont);
        FontMetrics lfm = g2.getFontMetrics();
        g2.drawString(label, cx - lfm.stringWidth(label) / 2, cy - r - 10);

        g2.setColor(TEXT_DIM);
        Font rangeFont = new Font("Monospaced", Font.PLAIN, 9);
        g2.setFont(rangeFont);
        g2.drawString(String.valueOf((int) minVal), cx - r - 8, cy + r / 2 + 18);
        g2.drawString(String.valueOf((int) maxVal), cx + r - 10, cy + r / 2 + 18);

        if (value >= critThreshold) {
            long pulse = (System.currentTimeMillis() / 400) % 2;
            if (pulse == 0) {
                g2.setColor(new Color(255, 50, 50, 80));
                g2.fillOval(cx - r - 5, cy - r - 5, (r + 5) * 2, (r + 5) * 2);
            }
        }

        g2.dispose();
    }

    private Color interpolateColor(double ratio) {
        double warnRatio = (warnThreshold - minVal) / (maxVal - minVal);
        double critRatio = (critThreshold - minVal) / (maxVal - minVal);

        if (ratio < warnRatio) {
            float t = (float)(ratio / warnRatio);
            return blend(lowColor, midColor, t);
        } else if (ratio < critRatio) {
            float t = (float)((ratio - warnRatio) / (critRatio - warnRatio));
            return blend(midColor, highColor, t);
        } else {
            return highColor;
        }
    }

    private Color blend(Color a, Color b, float t) {
        int r = (int)(a.getRed()   + (b.getRed()   - a.getRed())   * t);
        int g = (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl= (int)(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t);
        return new Color(r, g, bl);
    }
}
