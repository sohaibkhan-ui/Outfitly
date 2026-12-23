package outfitly.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import outfitly.model.ClothingItem;
import outfitly.service.ClothingService;

/**
 * The Wardrobe tab. Two views, like the Flutter app's push navigation: the grid (filters, favourites,
 * add) and the item details page opened by tapping a card (favourite, edit, delete).
 */
public class WardrobePanel extends JPanel {

    private static final String[] FILTERS = {"All", "Favorites", "Top", "Bottom", "Shoes", "Outerwear", "Accessory"};

    private final ClothingService service;
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(new BorderLayout());
    private final PagePanel detailsHolder = new PagePanel();
    private final JLabel subtitle = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private final List<RoundButton> chips = new ArrayList<>();
    private String filter = "All";
    private ClothingItem open; // the item whose details page is showing, or null

    public WardrobePanel(ClothingService service) {
        this.service = service;
        setLayout(cards);
        setBackground(Theme.BG);

        JPanel grid = new JPanel(new BorderLayout());
        grid.setOpaque(false);
        grid.add(buildHeader(), BorderLayout.NORTH);
        body.setOpaque(false);
        PagePanel page = new PagePanel();
        page.setLayout(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(6, 36, 32, 36));
        page.add(body, BorderLayout.NORTH);
        grid.add(Theme.styleScroll(new JScrollPane(page)), BorderLayout.CENTER);
        add(grid, "grid");

        detailsHolder.setLayout(new BorderLayout());
        add(Theme.styleScroll(new JScrollPane(detailsHolder)), "details");

        service.addListener(this::refresh);
        refresh();
    }

    // ---------- navigation between the two views ----------

    /** Opens the details page of an item. */
    public void showItem(ClothingItem item) {
        open = item;
        rebuildDetails();
        cards.show(this, "details");
    }

    /** Back to the grid. */
    public void showGrid() {
        open = null;
        cards.show(this, "grid");
    }

    boolean isShowingDetails() { return open != null; }

    // ---------- grid ----------

    private JComponent buildHeader() {
        RoundButton add = RoundButton.filled("+  Add item").compact();
        add.addActionListener(e -> openAddDialog());

        JPanel chipRow = new JPanel();
        chipRow.setLayout(new BoxLayout(chipRow, BoxLayout.X_AXIS));
        chipRow.setOpaque(false);
        for (String f : FILTERS) {
            RoundButton chip = RoundButton.chip(f.equals("Favorites") ? "\u2605  Favorites" : f);
            chip.setActive(f.equals(filter));
            chip.addActionListener(e -> { filter = f; refresh(); });
            chips.add(chip);
            chipRow.add(chip);
            chipRow.add(Box.createHorizontalStrut(8));
        }
        chipRow.add(Box.createHorizontalGlue());

        JPanel box = new JPanel(new BorderLayout(0, 18));
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder(30, 36, 12, 36));
        box.add(PageHeader.create("Collection", "My Wardrobe", subtitle, add), BorderLayout.NORTH);
        box.add(chipRow, BorderLayout.CENTER);
        return box;
    }

    private void openAddDialog() {
        new AddItemDialog(SwingUtilities.getWindowAncestor(this), service).setVisible(true);
    }

    private void refresh() {
        for (int i = 0; i < FILTERS.length; i++) chips.get(i).setActive(FILTERS[i].equals(filter));

        List<ClothingItem> items = service.filter(filter);
        int total = service.count();
        subtitle.setText(total == 0 ? "Nothing here yet" : total + (total == 1 ? " piece" : " pieces")
                + " in total \u00B7 showing " + items.size());

        body.removeAll();
        if (total == 0) {
            body.add(EmptyState.create("/assets/images/wardrobe-boutique.jpg", 0.5, 0.3,
                    "Your wardrobe is waiting",
                    "No clothes yet. Add the clothes you own, with a photo if you like, and Outfitly will help you turn them into outfits.",
                    "+  Add your first item", this::openAddDialog), BorderLayout.NORTH);
        } else if (items.isEmpty()) {
            JLabel empty = Theme.label("Nothing in \"" + filter + "\".", Theme.BODY, Theme.MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(60, 0, 0, 0));
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            body.add(empty, BorderLayout.NORTH);
        } else {
            JPanel grid = new JPanel(new FlowGridLayout(200, 270, 18, 18));
            grid.setOpaque(false);
            for (ClothingItem item : items)
                grid.add(new ItemCard(item, () -> service.toggleFavorite(item), () -> showItem(item)));
            body.add(grid, BorderLayout.NORTH);
        }
        body.revalidate();
        body.repaint();

        // keep an open details page in step with the data (edited, favourited, or deleted)
        if (open != null) {
            if (service.contains(open)) rebuildDetails(); else showGrid();
        }
    }

    // ---------- details ----------

    private void rebuildDetails() {
        detailsHolder.removeAll();
        ClothingItem item = open;
        detailsHolder.add(new ItemDetailsPanel(item,
                this::showGrid,
                () -> service.toggleFavorite(item),
                () -> new AddItemDialog(SwingUtilities.getWindowAncestor(this), service, item).setVisible(true),
                () -> {
                    if (Dialogs.confirm(this, "Delete item", "Delete \"" + item.getName()
                            + "\"? It will also be removed from any outfits that use it.", "Delete")) {
                        service.delete(item);
                    }
                }), BorderLayout.CENTER);
        detailsHolder.revalidate();
        detailsHolder.repaint();
    }
}
