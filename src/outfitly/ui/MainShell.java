package outfitly.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.function.Consumer;
import java.util.Map;
import javax.swing.*;
import outfitly.model.ClothingItem;
import outfitly.model.User;
import outfitly.service.ClothingService;
import outfitly.service.OutfitService;

/** The logged-in screen: dark sidebar with the 5 sections and a content area that swaps between them. */
public class MainShell extends JPanel {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private final WardrobePanel wardrobe;

    public MainShell(User user, ClothingService clothing, OutfitService outfitService, Navigator nav) {
        this(user, clothing, outfitService, nav, u -> { });
    }

    /** profileSaver is called after the user changes their city or favourite colours. */
    public MainShell(User user, ClothingService clothing, OutfitService outfitService, Navigator nav,
                     Consumer<User> profileSaver) {
        setLayout(new BorderLayout());

        content.setBackground(Theme.BG);
        wardrobe = new WardrobePanel(clothing);
        content.add(new HomePanel(user, clothing, outfitService, this::navigate, this::openItem), "home");
        content.add(wardrobe, "wardrobe");
        content.add(new OutfitsPanel(clothing, outfitService), "outfits");
        content.add(new PlannerPanel(outfitService), "planner");
        content.add(new ProfilePanel(user, nav, clothing, outfitService, profileSaver), "profile");

        add(buildSidebar(user), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        navigate("home");
    }

    /** Opens an item's details page in the Wardrobe tab. */
    private void openItem(ClothingItem item) {
        navigate("wardrobe");
        wardrobe.showItem(item);
    }

    /** Back to the Home tab (used when the same person logs in again). */
    public void showHome() { navigate("home"); }

    private JComponent buildSidebar(User user) {
        JPanel side = new JPanel();
        side.setBackground(Theme.PRIMARY);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(34, 18, 20, 18));
        side.setPreferredSize(new Dimension(248, 0));

        JLabel tag = Theme.eyebrow("Smart outfit planner", new Color(255, 255, 255, 120));
        JLabel logo = Theme.label("Outfitly", Theme.display(30), Color.WHITE);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        tag.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        logo.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        side.add(tag);
        side.add(Box.createVerticalStrut(2));
        side.add(logo);
        side.add(Box.createVerticalStrut(38));

        String[][] items = {{"home", "Home"}, {"wardrobe", "Wardrobe"}, {"outfits", "Outfits"},
                {"planner", "Planner"}, {"profile", "Profile"}};
        for (String[] it : items) {
            NavButton b = new NavButton(it[1]);
            b.addActionListener(e -> {
                if (it[0].equals("wardrobe")) wardrobe.showGrid(); // clicking the tab always returns to the grid
                navigate(it[0]);
            });
            navButtons.put(it[0], b);
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }
        side.add(Box.createVerticalGlue());
        side.add(userChip(user));
        return side;
    }

    /** Small card at the bottom of the sidebar showing who is logged in. Clicking it opens the profile. */
    private JComponent userChip(User user) {
        RoundPanel chip = new RoundPanel(16, new Color(255, 255, 255, 20), null);
        chip.setLayout(new BorderLayout(12, 0));
        chip.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JComponent avatar = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.display(16));
                String letter = user.getName().isEmpty() ? "?" : user.getName().substring(0, 1).toUpperCase();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(letter, (getWidth() - fm.stringWidth(letter)) / 2, getHeight() / 2 + fm.getAscent() / 3);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(36, 36));
        JPanel avatarWrap = new JPanel(new GridBagLayout());
        avatarWrap.setOpaque(false);
        avatarWrap.add(avatar);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Theme.label(user.getName(), Theme.BOLD, Color.WHITE));
        text.add(Theme.label(user.getEmail(), Theme.SMALL, new Color(255, 255, 255, 130)));

        chip.add(avatarWrap, BorderLayout.WEST);
        chip.add(text, BorderLayout.CENTER);
        chip.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { navigate("profile"); }
        });
        chip.setAlignmentX(Component.LEFT_ALIGNMENT);
        chip.setMaximumSize(new Dimension(Integer.MAX_VALUE, chip.getPreferredSize().height));
        return chip;
    }

    private void navigate(String key) {
        cards.show(content, key);
        navButtons.forEach((k, b) -> b.setSelected(k.equals(key)));
    }

    /** Sidebar entry: soft highlight and an accent bar when selected, lighter highlight on hover. */
    private static class NavButton extends JButton {
        private boolean hover;

        NavButton(String text) {
            super(text);
            setFont(Theme.ui(Font.BOLD, 14));
            setForeground(Color.WHITE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(new Color(255, 255, 255, 26));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 11, 4, getHeight() - 22, 4, 4);
            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
            g2.dispose();
            setForeground(isSelected() ? Color.WHITE : new Color(255, 255, 255, 185));
            super.paintComponent(g);
        }
    }
}
