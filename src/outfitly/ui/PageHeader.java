package outfitly.ui;

import java.awt.*;
import javax.swing.*;

/** The title block at the top of every main screen: small caption, serif title, subtitle and one action button. */
final class PageHeader {
    private PageHeader() {}

    static JComponent create(String eyebrow, String title, JLabel subtitle, JComponent action) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel e = Theme.eyebrow(eyebrow, Theme.ACCENT);
        JLabel t = Theme.label(title, Theme.TITLE, Theme.TEXT);
        e.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(e);
        titles.add(Box.createVerticalStrut(6));
        titles.add(t);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);
        p.add(titles, BorderLayout.CENTER);

        if (action != null) {
            // a GridBagLayout keeps the button at its natural size, centred vertically (it never stretches)
            JPanel wrap = new JPanel(new GridBagLayout());
            wrap.setOpaque(false);
            wrap.add(action);
            p.add(wrap, BorderLayout.EAST);
        }
        return p;
    }
}
