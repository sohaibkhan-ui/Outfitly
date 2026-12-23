package outfitly.ui;

import java.awt.*;
import javax.swing.*;

/** Stand-in for tabs that are built in later parts of the project. */
public class PlaceholderPanel extends JPanel {
    public PlaceholderPanel(String title, String description, String comingIn) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BG);

        RoundPanel card = new RoundPanel(24, Theme.SURFACE, Theme.BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 48, 36, 48));

        JLabel t = Theme.label(title, Theme.TITLE, Theme.TEXT);
        JLabel d = Theme.label(description, Theme.BODY, Theme.MUTED);
        JLabel badge = Theme.label("Coming in " + comingIn, Theme.BOLD, Theme.ACCENT);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        d.setAlignmentX(Component.CENTER_ALIGNMENT);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(t);
        card.add(Box.createVerticalStrut(8));
        card.add(d);
        card.add(Box.createVerticalStrut(18));
        card.add(badge);
        add(card);
    }
}
