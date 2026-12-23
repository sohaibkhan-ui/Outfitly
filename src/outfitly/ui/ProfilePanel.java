package outfitly.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import outfitly.model.User;
import outfitly.service.ClothingService;
import outfitly.service.OutfitService;

public class ProfilePanel extends JPanel {
    private final User user;
    private final Consumer<User> onSave;
    private final Component dialogParent = this;
    private final JPanel stats = new JPanel(new GridLayout(1, 3, 0, 0));
    private final JPanel settings = new JPanel();

    public ProfilePanel(User user, Navigator nav) { this(user, nav, null, null); }

    public ProfilePanel(User user, Navigator nav, ClothingService clothing, OutfitService outfits) {
        this(user, nav, clothing, outfits, u -> { });
    }

    /** onSave is called after the city or favourite colours change, so they can be stored in the database. */
    public ProfilePanel(User user, Navigator nav, ClothingService clothing, OutfitService outfits, Consumer<User> onSave) {
        this.user = user;
        this.onSave = onSave;
        setLayout(new GridBagLayout());
        setBackground(Theme.BG);

        RoundPanel card = new RoundPanel(26, Theme.SURFACE, Theme.BORDER) {
            @Override public Dimension getPreferredSize() {
                return new Dimension(480, super.getPreferredSize().height); // fixed width, height follows content
            }
        };
        card.shadow();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(34, 44, 30, 44));

        JComponent avatar = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT_TINT);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(Theme.ACCENT);
                g2.setFont(Theme.display(34));
                String letter = user.getName().isEmpty() ? "?" : user.getName().substring(0, 1).toUpperCase();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(letter, (getWidth() - fm.stringWidth(letter)) / 2, getHeight() / 2 + fm.getAscent() / 3);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(88, 88));
        avatar.setMaximumSize(new Dimension(88, 88));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name = Theme.label(user.getName(), Theme.display(26), Theme.TEXT);
        JLabel email = Theme.label(user.getEmail(), Theme.BODY, Theme.MUTED);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        email.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(avatar);
        card.add(Box.createVerticalStrut(14));
        card.add(name);
        card.add(Box.createVerticalStrut(2));
        card.add(email);
        card.add(Box.createVerticalStrut(24));

        stats.setOpaque(false);
        stats.setAlignmentX(Component.CENTER_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        card.add(stats);
        card.add(Box.createVerticalStrut(22));

        settings.setOpaque(false);
        settings.setLayout(new BoxLayout(settings, BoxLayout.Y_AXIS));
        settings.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(settings);
        card.add(Box.createVerticalStrut(22));

        RoundButton logout = RoundButton.outlined("Log out").compact();
        logout.setAlignmentX(Component.CENTER_ALIGNMENT);
        logout.addActionListener(e -> nav.showLogin());
        card.add(logout);

        add(card);

        refreshStats(clothing, outfits);
        refreshSettings();
        if (clothing != null) clothing.addListener(() -> refreshStats(clothing, outfits));
        if (outfits != null) outfits.addListener(() -> refreshStats(clothing, outfits));
    }

    private void refreshStats(ClothingService clothing, OutfitService outfits) {
        stats.removeAll();
        stats.add(stat(clothing == null ? "0" : String.valueOf(clothing.count()), "Items", false));
        stats.add(stat(outfits == null ? "0" : String.valueOf(outfits.count()), "Outfits", true));
        stats.add(stat(clothing == null ? "0" : String.valueOf(clothing.favoriteCount()), "Favourites", true));
        stats.revalidate();
        stats.repaint();
    }

    private JPanel stat(String value, String label, boolean divider) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(divider ? BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER) : BorderFactory.createEmptyBorder());
        JLabel v = Theme.label(value, Theme.display(28), Theme.TEXT);
        JLabel l = Theme.label(label, Theme.SMALL, Theme.MUTED);
        v.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(v);
        p.add(l);
        return p;
    }

    private void refreshSettings() {
        settings.removeAll();
        String city = user.getCity();
        settings.add(settingRow("City (for weather)", city.isEmpty() ? "Not set" : city, city.isEmpty(), () -> {
            String entered = Dialogs.input(dialogParent, "Your city",
                    "Used for weather-aware suggestions.", user.getCity(), "City name");
            if (entered != null) {
                user.setCity(entered);
                onSave.accept(user);
                refreshSettings();
            }
        }));
        settings.add(Box.createVerticalStrut(10));
        List<String> colors = user.getFavoriteColors();
        settings.add(settingRow("My Style", colors.isEmpty() ? "Choose your favourite colours" : String.join(", ", colors),
                colors.isEmpty(), () -> {
            List<String> chosen = ColorPrefsDialog.choose(dialogParent, user.getFavoriteColors());
            if (chosen != null) {
                user.setFavoriteColors(chosen);
                onSave.accept(user);
                refreshSettings();
            }
        }));
        settings.revalidate();
        settings.repaint();
    }

    private JComponent settingRow(String title, String value, boolean empty, Runnable action) {
        RoundPanel row = new RoundPanel(16, Theme.BG, Theme.BORDER);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(BorderFactory.createEmptyBorder(13, 18, 13, 16));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        labels.add(Theme.label(title, Theme.BOLD, Theme.TEXT));
        labels.add(Box.createVerticalStrut(2));
        labels.add(Theme.label(value, Theme.SMALL, empty ? Theme.HINT : Theme.MUTED));
        row.add(labels, BorderLayout.CENTER);
        row.add(Theme.label("\u203A", Theme.display(22), Theme.MUTED), BorderLayout.EAST);

        MouseAdapter click = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
        };
        row.addMouseListener(click);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }
}
