package outfitly.ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;
import outfitly.service.ClothingService;
import outfitly.service.OutfitService;

/** Create, view, favourite, wear and delete saved outfit combinations. Every piece is shown with its photo. */
public class OutfitsPanel extends JPanel {
    private final ClothingService clothing;
    private final OutfitService outfits;
    private final JPanel body = new JPanel(new BorderLayout());
    private final JLabel subtitle = Theme.label(" ", Theme.BODY, Theme.MUTED);

    public OutfitsPanel(ClothingService clothing, OutfitService outfits) {
        this.clothing = clothing;
        this.outfits = outfits;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        // compact button: kept at its natural size by PageHeader instead of stretching to the header height
        RoundButton create = RoundButton.filled("+  Create outfit").compact();
        create.addActionListener(e -> createOutfit());
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(30, 36, 16, 36));
        head.add(PageHeader.create("Lookbook", "My Outfits", subtitle, create), BorderLayout.CENTER);
        add(head, BorderLayout.NORTH);

        body.setOpaque(false);
        PagePanel page = new PagePanel();
        page.setLayout(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(6, 36, 32, 36));
        page.add(body, BorderLayout.NORTH);
        add(Theme.styleScroll(new JScrollPane(page)), BorderLayout.CENTER);

        outfits.addListener(this::refresh);
        clothing.addListener(this::refresh);
        refresh();
    }

    private void createOutfit() {
        if (clothing.getAll().isEmpty()) {
            Dialogs.info(this, "Your wardrobe is empty", "Add some clothing to your wardrobe before creating an outfit.");
            return;
        }
        new OutfitBuilderDialog(SwingUtilities.getWindowAncestor(this), clothing, outfits).setVisible(true);
    }

    private void refresh() {
        List<Outfit> all = outfits.getAll();
        subtitle.setText(all.isEmpty() ? "Nothing saved yet"
                : all.size() + (all.size() == 1 ? " saved outfit" : " saved outfits"));

        body.removeAll();
        if (all.isEmpty()) {
            body.add(EmptyState.create("/assets/images/wardrobe-neutral.jpg", 0.5, 0.55,
                    "Create your first look",
                    "Combine pieces from your wardrobe into an outfit, then save it and plan it for any day.",
                    "+  Create outfit", this::createOutfit), BorderLayout.NORTH);
        } else {
            JPanel grid = new JPanel(new FlowGridLayout(420, 232, 18, 18));
            grid.setOpaque(false);
            for (Outfit o : all) grid.add(card(o));
            body.add(grid, BorderLayout.NORTH);
        }
        body.revalidate();
        body.repaint();
    }

    private JComponent card(Outfit o) {
        RoundPanel card = new RoundPanel(22, Theme.SURFACE, Theme.BORDER).shadow();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 16));

        // header: name, occasion tag, worn count, favourite heart
        JPanel meta = Theme.rowLeft(8, (JComponent) Theme.pill(o.getOccasion(), Theme.ACCENT_TINT, Theme.ACCENT_DARK),
                Theme.label("Worn " + o.getWornCount() + (o.getWornCount() == 1 ? " time" : " times"),
                        Theme.SMALL, Theme.MUTED));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel name = Theme.label(o.getName(), Theme.display(20), Theme.TEXT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(name);
        titles.add(Box.createVerticalStrut(6));
        titles.add(meta);

        JButton heart = ItemCard.heartButton(o.isFavorite());
        heart.setToolTipText(o.isFavorite() ? "Remove from favourites" : "Add to favourites");
        heart.addActionListener(e -> outfits.toggleFavorite(o));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(titles, BorderLayout.CENTER);
        JPanel heartWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        heartWrap.setOpaque(false);
        heartWrap.add(heart);
        head.add(heartWrap, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        // the pieces, each with its own photo
        List<ClothingItem> pieces = o.getItems();
        int max = 5;
        List<JComponent> pics = new java.util.ArrayList<>();
        for (int i = 0; i < Math.min(max, pieces.size()); i++) pics.add(new ItemPicture(pieces.get(i), 72, 14));
        if (pieces.size() > max) pics.add(Theme.label("+" + (pieces.size() - max), Theme.H2, Theme.MUTED));
        JPanel thumbs = Theme.rowLeft(8, pics.toArray(new JComponent[0]));
        JPanel thumbsTop = new JPanel(new BorderLayout());
        thumbsTop.setOpaque(false);
        thumbsTop.add(thumbs, BorderLayout.NORTH);
        card.add(thumbsTop, BorderLayout.CENTER);

        // actions
        RoundButton worn = RoundButton.outlined("I wore this").compact();
        worn.addActionListener(e -> {
            outfits.markWorn(o);
            Dialogs.info(this, "Logged", "\"" + o.getName() + "\" was marked as worn today.");
        });
        RoundButton remove = RoundButton.danger("Delete").compact();
        remove.addActionListener(e -> {
            if (Dialogs.confirm(this, "Delete outfit", "Delete \"" + o.getName()
                    + "\"? It will also be removed from your planner.", "Delete")) outfits.remove(o);
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(worn);
        actions.add(remove);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }
}
