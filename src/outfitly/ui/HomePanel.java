package outfitly.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.*;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;
import outfitly.model.User;
import outfitly.service.ClothingService;
import outfitly.service.OutfitService;

/** Home: a photo banner with the greeting, quick stats, today's plan and the most recently added clothes. */
public class HomePanel extends JPanel {

    private final ClothingService service;
    private final OutfitService outfitService;
    private final PagePanel content = new PagePanel();
    private final String greetingName;
    private final Consumer<String> navigate;
    private final Consumer<ClothingItem> openItem;
    private final CoverImage heroPhoto = new CoverImage("/assets/images/wardrobe-neutral.jpg", 1700, 0.5, 0.6);

    public HomePanel(User user, ClothingService service, OutfitService outfitService, Consumer<String> navigate,
                     Consumer<ClothingItem> openItem) {
        this.service = service;
        this.outfitService = outfitService;
        this.greetingName = user.getName().split(" ")[0];
        this.navigate = navigate;
        this.openItem = openItem;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(30, 36, 32, 36));
        add(Theme.styleScroll(new JScrollPane(content)), BorderLayout.CENTER);

        service.addListener(this::rebuild);
        outfitService.addListener(this::rebuild);
        rebuild();
    }

    private String greeting() {
        int h = LocalTime.now().getHour();
        String part = h < 12 ? "Good morning" : h < 18 ? "Good afternoon" : "Good evening";
        return part + ", " + greetingName;
    }

    private void addFull(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(c);
    }

    private void rebuild() {
        content.removeAll();

        addFull(hero());
        content.add(Box.createVerticalStrut(22));

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("Clothing items", String.valueOf(service.count())));
        stats.add(statCard("Favourites", String.valueOf(service.favoriteCount())));
        stats.add(statCard("Saved outfits", String.valueOf(outfitService.count())));
        stats.add(statCard("Times worn", String.valueOf(service.totalWorn())));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, stats.getPreferredSize().height));
        addFull(stats);

        Outfit today = outfitService.getPlanned(LocalDate.now());
        if (today != null) {
            content.add(Box.createVerticalStrut(18));
            addFull(todayCard(today));
        }

        content.add(Box.createVerticalStrut(30));
        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        recentHeader.add(Theme.label("Recently added", Theme.display(22), Theme.TEXT), BorderLayout.WEST);
        RoundButton viewAll = RoundButton.outlined("View wardrobe").compact();
        viewAll.addActionListener(e -> navigate.accept("wardrobe"));
        recentHeader.add(viewAll, BorderLayout.EAST);
        recentHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, recentHeader.getPreferredSize().height));
        addFull(recentHeader);
        content.add(Box.createVerticalStrut(14));

        List<ClothingItem> recent = service.recent(4);
        if (recent.isEmpty()) {
            addFull(EmptyState.create("/assets/images/wardrobe-boutique.jpg", 0.5, 0.3,
                    "Start your wardrobe",
                    "Nothing here yet. Add your first piece and it will show up here.",
                    "+  Add clothing item", this::openAddDialog));
        } else {
            JPanel grid = new JPanel(new FlowGridLayout(180, 270, 16, 16));
            grid.setOpaque(false);
            for (ClothingItem item : recent) grid.add(new ItemCard(item, () -> service.toggleFavorite(item), () -> openItem.accept(item)));
            addFull(grid);
        }
        content.add(Box.createVerticalGlue());

        content.revalidate();
        content.repaint();
    }

    private void openAddDialog() {
        new AddItemDialog(SwingUtilities.getWindowAncestor(this), service).setVisible(true);
    }

    // ---------- photo banner ----------

    private JComponent hero() {
        JPanel hero = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g.setClip(new RoundRectangle2D.Float(0, 0, w, h, 28, 28));
                g.setColor(Theme.PRIMARY);
                g.fillRect(0, 0, w, h);
                if (heroPhoto.isAvailable()) {
                    // the photo fills the right side, zoomed on the clothes rack, and fades into the ink panel
                    int px = (int) (w * 0.38);
                    heroPhoto.paintZoom(g, px, 0, w - px, h, 0.46, 0.43, 1.65);
                    g.setPaint(new GradientPaint(px, 0, Theme.PRIMARY, px + (w - px) * 0.55f, 0, new Color(30, 27, 38, 0)));
                    g.fillRect(px, 0, w - px, h);
                }
                g.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(30, 38, 28, 38));
        hero.setPreferredSize(new Dimension(100, 236));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 236));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel date = Theme.eyebrow(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)),
                new Color(0xF2B9A5));
        JLabel hello = Theme.label(greeting(), Theme.display(34), Color.WHITE);
        int n = service.count(), o = outfitService.count();
        String line = n == 0 ? "Your wardrobe is empty. Add your first piece to get started."
                : n + (n == 1 ? " piece" : " pieces") + " in your wardrobe \u00B7 " + o + (o == 1 ? " saved outfit" : " saved outfits");
        JLabel sub = Theme.label(line, Theme.BODY, new Color(255, 255, 255, 205));

        RoundButton add = RoundButton.filled("+  Add clothing item").compact();
        add.addActionListener(e -> openAddDialog());
        RoundButton create = RoundButton.light("Create outfit").compact();
        create.addActionListener(e -> navigate.accept("outfits"));
        JPanel buttons = Theme.rowLeft(10, add, create);

        for (JComponent c : new JComponent[]{date, hello, sub}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(date);
        text.add(Box.createVerticalStrut(8));
        text.add(hello);
        text.add(Box.createVerticalStrut(6));
        text.add(sub);
        text.add(Box.createVerticalGlue());
        text.add(buttons);
        hero.add(text, BorderLayout.CENTER);
        return hero;
    }

    private JComponent statCard(String label, String value) {
        RoundPanel card = new RoundPanel(20, Theme.SURFACE, Theme.BORDER).shadow();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        JLabel v = Theme.label(value, Theme.display(34), Theme.TEXT);
        JLabel l = Theme.label(label, Theme.SMALL, Theme.MUTED);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(v);
        card.add(Box.createVerticalStrut(2));
        card.add(l);
        return card;
    }

    private JComponent todayCard(Outfit o) {
        RoundPanel card = new RoundPanel(20, Theme.SURFACE, Theme.BORDER).shadow();
        card.setLayout(new BorderLayout(18, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 18));

        List<JComponent> pics = new java.util.ArrayList<>();
        for (ClothingItem item : o.getItems()) {
            if (pics.size() == 4) break;
            pics.add(new ItemPicture(item, 58, 12));
        }
        JPanel thumbs = Theme.rowLeft(8, pics.toArray(new JComponent[0]));
        thumbs.setMaximumSize(null);
        card.add(thumbs, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Box.createVerticalGlue());
        text.add(Theme.eyebrow("Planned for today", Theme.ACCENT));
        text.add(Box.createVerticalStrut(3));
        text.add(Theme.label(o.getName(), Theme.H2, Theme.TEXT));
        text.add(Theme.label(o.getOccasion(), Theme.SMALL, Theme.MUTED));
        text.add(Box.createVerticalGlue());
        card.add(text, BorderLayout.CENTER);

        RoundButton open = RoundButton.outlined("Open planner").compact();
        open.addActionListener(e -> navigate.accept("planner"));
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(open);
        card.add(wrap, BorderLayout.EAST);
        return card;
    }
}
