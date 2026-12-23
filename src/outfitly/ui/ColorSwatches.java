package outfitly.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import outfitly.model.ClothingItem;

/** Round colour swatches with a tick on the chosen one and a "Selected: ..." caption. Starts with none selected. */
final class ColorSwatches extends JPanel {
    private final List<Swatch> swatches = new ArrayList<>();
    private final JLabel caption = Theme.label("Choose a colour", Theme.SMALL, Theme.HINT);
    private String selected;

    ColorSwatches(int widthHint) {
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JPanel wrap = new JPanel(new WrapLayout(FlowLayout.LEFT, 0, 0, widthHint));
        wrap.setOpaque(false);
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String name : ClothingItem.COLORS) {
            Swatch s = new Swatch(name);
            swatches.add(s);
            JPanel cell = new JPanel(new BorderLayout());
            cell.setOpaque(false);
            cell.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 8));
            cell.add(s, BorderLayout.CENTER);
            wrap.add(cell);
        }
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        caption.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 0));
        add(wrap);
        add(caption);
    }

    String getSelected() { return selected; }

    void setSelected(String name) {
        selected = name;
        caption.setText(name == null ? "Choose a colour" : "Selected: " + name);
        caption.setForeground(name == null ? Theme.HINT : Theme.MUTED);
        for (Swatch s : swatches) s.repaint();
    }

    private final class Swatch extends JComponent {
        private final String name;

        Swatch(String name) {
            this.name = name;
            Dimension d = new Dimension(38, 38);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setToolTipText(name);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { setSelected(name); }
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean on = name.equals(selected);
            Color c = Theme.colorOf(name);
            int d = 28, x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
            if (on) {
                g.setColor(Theme.ACCENT);
                g.setStroke(new BasicStroke(2.4f));
                g.drawOval(x - 4, y - 4, d + 7, d + 7);
            }
            g.setColor(c);
            g.fillOval(x, y, d, d);
            g.setColor(new Color(0, 0, 0, 45));
            g.setStroke(new BasicStroke(1f));
            g.drawOval(x, y, d, d);
            if (on) {
                g.setColor(Theme.luminance(c) > 0.55 ? Color.BLACK : Color.WHITE);
                g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(x + 8, y + 14, x + 12, y + 18);
                g.drawLine(x + 12, y + 18, x + 20, y + 9);
            }
            g.dispose();
        }
    }
}
