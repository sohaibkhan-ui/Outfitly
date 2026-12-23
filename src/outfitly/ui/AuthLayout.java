package outfitly.ui;

import java.awt.*;
import javax.swing.*;

/**
 * Shared split-screen layout for Login and Sign up: a full-height photo on the left (one of the photos
 * bundled in assets/images) and the form on the right.
 */
final class AuthLayout {
    private AuthLayout() {}

    static JPanel build(String eyebrow, String heading, String subheading, JComponent form,
                        String photoResource, double focusX, double focusY) {
        return build(eyebrow, heading, subheading, form, photoResource, focusX, focusY, null);
    }

    /** onBack (may be null) adds a back arrow in the top-left corner of the form side. */
    static JPanel build(String eyebrow, String heading, String subheading, JComponent form,
                        String photoResource, double focusX, double focusY, Runnable onBack) {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG);

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.weightx = 0.54;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        root.add(photoPanel(photoResource, focusX, focusY), left);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BG);
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        if (onBack != null) {
            RoundButton back = RoundButton.outlined("\u2039  Back").compact();
            back.addActionListener(e -> onBack.run());
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            top.setOpaque(false);
            top.setBorder(BorderFactory.createEmptyBorder(26, 28, 0, 0));
            top.add(back);
            right.add(top, BorderLayout.NORTH);
        }
        right.add(center, BorderLayout.CENTER);
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel e = Theme.eyebrow(eyebrow, Theme.ACCENT);
        JLabel h = Theme.label(heading, Theme.display(34), Theme.TEXT);
        JLabel s = Theme.label(subheading, Theme.BODY, Theme.MUTED);
        for (JComponent c : new JComponent[]{e, h, s, form}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(e);
        box.add(Box.createVerticalStrut(10));
        box.add(h);
        box.add(Box.createVerticalStrut(6));
        box.add(s);
        box.add(Box.createVerticalStrut(28));
        box.add(form);
        box.setPreferredSize(new Dimension(380, box.getPreferredSize().height));
        center.add(box);

        GridBagConstraints r = new GridBagConstraints();
        r.gridx = 1;
        r.weightx = 0.46;
        r.weighty = 1;
        r.fill = GridBagConstraints.BOTH;
        root.add(right, r);
        return root;
    }

    private static JPanel photoPanel(String resource, double fx, double fy) {
        final CoverImage photo = new CoverImage(resource, 1500, fx, fy);

        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                int w = getWidth(), h = getHeight();
                if (photo.isAvailable()) {
                    photo.paint(g, 0, 0, w, h);
                } else {
                    g.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, w, h, new Color(0x4A3F6B)));
                    g.fillRect(0, 0, w, h);
                }
                // dark fade at the bottom so the brand text stays readable
                g.setPaint(new GradientPaint(0, h * 0.45f, new Color(30, 27, 38, 0), 0, h, new Color(30, 27, 38, 225)));
                g.fillRect(0, 0, w, h);
                g.dispose();
            }
        };
        p.setPreferredSize(new Dimension(520, 600));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(0, 48, 48, 48));
        JLabel tag = Theme.eyebrow("Smart outfit planner", new Color(255, 255, 255, 190));
        JLabel logo = Theme.label("Outfitly", Theme.display(46), Color.WHITE);
        JLabel line = Theme.label("Know what you own. Wear what you love.", Theme.BODY, new Color(255, 255, 255, 215));
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(tag);
        brand.add(Box.createVerticalStrut(6));
        brand.add(logo);
        brand.add(Box.createVerticalStrut(8));
        brand.add(line);
        p.add(brand, BorderLayout.SOUTH);
        return p;
    }

    /** Text-style link button used under the forms ("Create an account" / "Log in"). */
    static JButton link(String text) {
        JButton b = new JButton(text);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setFont(Theme.BOLD);
        b.setForeground(Theme.ACCENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createEmptyBorder());
        return b;
    }

    /** Full-width primary button for the forms. */
    static RoundButton primary(String text) {
        RoundButton b = RoundButton.filled(text);
        b.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        Theme.fullWidth(b);
        return b;
    }
}
