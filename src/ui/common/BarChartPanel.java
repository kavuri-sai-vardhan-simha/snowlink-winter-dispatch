package ui.common;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

/**
 * A horizontal bar chart drawn with Java2D (no extra libraries), used on
 * the City Works dashboard.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public class BarChartPanel extends JPanel {

    private static final Color BAR = new Color(36, 99, 170);
    private static final Color GRID = new Color(225, 230, 238);

    private Map<String, Integer> data = new LinkedHashMap<>();
    private String chartTitle = "";

    public BarChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(700, 320));
    }

    /**
     * Shows new data.
     *
     * @param title chart title
     * @param data  label to value, drawn in the given order
     */
    public void setData(String title, Map<String, Integer> data) {
        this.chartTitle = title;
        this.data = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setColor(new Color(18, 52, 86));
        g.setFont(getFont().deriveFont(Font.BOLD, 15f));
        g.drawString(chartTitle, 16, 26);
        if (data.isEmpty()) {
            g.setColor(Color.GRAY);
            g.setFont(getFont().deriveFont(13f));
            g.drawString("No data yet.", 16, 60);
            g.dispose();
            return;
        }
        g.setFont(getFont().deriveFont(12f));
        FontMetrics fm = g.getFontMetrics();
        int labelW = 0;
        for (String k : data.keySet()) {
            labelW = Math.max(labelW, fm.stringWidth(k));
        }
        labelW = Math.min(labelW, w / 3);
        int max = 1;
        for (int v : data.values()) {
            max = Math.max(max, v);
        }
        int left = 24 + labelW;
        int top = 44;
        int chartW = Math.max(50, w - left - 60);
        int rowH = Math.max(16, Math.min(30, (h - top - 16) / data.size()));
        int barH = (int) (rowH * 0.65);
        g.setColor(GRID);
        for (int i = 0; i <= 4; i++) {
            int x = left + chartW * i / 4;
            g.drawLine(x, top - 4, x, top + rowH * data.size());
        }
        int y = top;
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            String label = e.getKey() == null ? "(none)" : e.getKey();
            while (fm.stringWidth(label) > labelW && label.length() > 4) {
                label = label.substring(0, label.length() - 2);
            }
            g.setColor(Color.DARK_GRAY);
            g.drawString(label, left - 8 - fm.stringWidth(label), y + barH / 2 + fm.getAscent() / 2 - 1);
            int bw = (int) Math.round((double) chartW * e.getValue() / max);
            g.setColor(BAR);
            g.fillRoundRect(left, y, Math.max(bw, 2), barH, 6, 6);
            g.setColor(Color.DARK_GRAY);
            g.drawString(String.valueOf(e.getValue()), left + bw + 6, y + barH / 2 + fm.getAscent() / 2 - 1);
            y += rowH;
        }
        g.dispose();
    }
}
