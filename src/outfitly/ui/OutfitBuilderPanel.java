package outfitly.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;
import outfitly.service.ClothingService;
import outfitly.service.OutfitService;

/**
 * Create an outfit. Left: tap the wardrobe pieces you want (each shown with its own photo).
 * Right: a live preview of the look, the outfit name and the occasion.
 */
public class OutfitBuilderPanel extends JPanel {

    private static final String[] FILTERS = {"All", "Top", "Bottom", "Shoes", "Outerwear", "Accessory"};

    private final ClothingService clothing;
    private final OutfitService outfits;
    private final Runnable onDone;
    private final RoundButton saveButton = RoundButton.filled("Save outfit").compact();

    private final Set<ClothingItem> selected = new LinkedHashSet<>();
    private String filter = "All";

    final JPanel tiles = new JPanel();
    private final List<RoundButton> chips = new ArrayList<>();
    final JPanel previewHolder = new JPanel(new BorderLayout());
    final JLabel count = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    final JTextField name = Theme.field("Name your outfit");
    final JComboBox<String> occasion = Theme.placeholderCombo("Select occasion", ClothingItem.OCCASIONS);
    final JLabel error = Theme.label(" ", Theme.SMALL, Theme.ERROR);

    /** onDone is called after the outfit is saved or the builder is cancelled (the dialog closes itself). */
    public OutfitBuilderPanel(ClothingService clothing, OutfitService outfits, Runnable onDone) {
        super(new BorderLayout(26, 0));
        this.clothing = clothing;
        this.outfits = outfits;
        this.onDone = onDone;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
        add(buildPicker(), BorderLayout.CENTER);
        add(buildPreviewCard(), BorderLayout.EAST);
        setPreferredSize(new Dimension(980, 640));
        refreshTiles();
        refreshPreview();
    }

    @Override public void addNotify() {
        super.addNotify();
        JRootPane root = getRootPane();
        if (root != null) root.setDefaultButton(saveButton);
    }

    // ---------- left: choose pieces ----------

    private JComponent buildPicker() {
        JPanel left = new JPanel(new BorderLayout(0, 14));
        left.setOpaque(false);

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel eyebrow = Theme.eyebrow("Step 1", Theme.ACCENT);
        JLabel title = Theme.label("Choose your pieces", Theme.display(24), Theme.TEXT);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel chipRow = new JPanel();
        chipRow.setLayout(new BoxLayout(chipRow, BoxLayout.X_AXIS));
        chipRow.setOpaque(false);
        chipRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String f : FILTERS) {
            RoundButton chip = RoundButton.chip(f);
            chip.setActive(f.equals(filter));
            chip.addActionListener(e -> { filter = f; refreshTiles(); });
            chips.add(chip);
            chipRow.add(chip);
            chipRow.add(Box.createHorizontalStrut(6));
        }
        chipRow.add(Box.createHorizontalGlue());

        head.add(eyebrow);
        head.add(Box.createVerticalStrut(2));
        head.add(title);
        head.add(Box.createVerticalStrut(14));
        head.add(chipRow);
        left.add(head, BorderLayout.NORTH);

        tiles.setOpaque(false);
        PagePanel page = new PagePanel();
        page.setLayout(new BorderLayout());
        page.setBorder(BorderFactory.createEmptyBorder(2, 0, 4, 8));
        page.add(tiles, BorderLayout.NORTH);
        left.add(Theme.styleScroll(new JScrollPane(page)), BorderLayout.CENTER);
        return left;
    }

    private void refreshTiles() {
        for (int i = 0; i < FILTERS.length; i++) chips.get(i).setActive(FILTERS[i].equals(filter));
        tiles.removeAll();
        List<ClothingItem> items = clothing.filter(filter);
        if (items.isEmpty()) {
            tiles.setLayout(new BorderLayout());
            JLabel none = Theme.label("No pieces in this category yet.", Theme.BODY, Theme.MUTED);
            none.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
            none.setHorizontalAlignment(SwingConstants.CENTER);
            tiles.add(none, BorderLayout.CENTER);
        } else {
            tiles.setLayout(new FlowGridLayout(116, 158, 12, 12));
            for (ClothingItem item : items) tiles.add(new Tile(item));
        }
        tiles.revalidate();
        tiles.repaint();
    }

    /** One selectable wardrobe piece: its photo and name, with an accent frame and a tick when chosen. */
    final class Tile extends RoundPanel {
        private final ClothingItem item;

        Tile(ClothingItem item) {
            super(16, Theme.SURFACE, Theme.BORDER);
            this.item = item;
            setLayout(new BorderLayout(0, 6));
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            ItemPicture pic = new ItemPicture(item, 11);
            JLabel label = Theme.label(item.getName(), Theme.SMALL_BOLD, Theme.TEXT);
            add(pic, BorderLayout.CENTER);
            add(label, BorderLayout.SOUTH);
            MouseAdapter toggle = new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { toggle(); }
            };
            addMouseListener(toggle);
            pic.addMouseListener(toggle);
            label.addMouseListener(toggle);
        }

        private void toggle() {
            if (!selected.remove(item)) selected.add(item);
            error.setText(" ");
            repaint();
            refreshPreview();
        }

        @Override protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            if (!selected.contains(item)) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1, h = getHeight() - 1;
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2.4f));
            g2.drawRoundRect(1, 1, w - 2, h - 2, 16, 16);
            int d = 22, x = w - d - 10, y = 10;
            g2.fillOval(x, y, d, d);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 6, y + 11, x + 10, y + 15);
            g2.drawLine(x + 10, y + 15, x + 17, y + 7);
            g2.dispose();
        }
    }

    // ---------- right: preview and details ----------

    private JComponent buildPreviewCard() {
        RoundPanel card = new RoundPanel(22, Theme.SURFACE, Theme.BORDER).shadow();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(22, 22, 18, 22));
        card.setPreferredSize(new Dimension(360, 100));

        JLabel eyebrow = Theme.eyebrow("Step 2", Theme.ACCENT);
        JLabel title = Theme.label("Your look", Theme.display(24), Theme.TEXT);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        count.setAlignmentX(Component.LEFT_ALIGNMENT);

        previewHolder.setOpaque(false);
        previewHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewHolder.setPreferredSize(new Dimension(300, 246));
        previewHolder.setMaximumSize(new Dimension(Integer.MAX_VALUE, 246));

        error.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundButton cancel = RoundButton.outlined("Cancel").compact();
        RoundButton save = saveButton;
        cancel.addActionListener(e -> onDone.run());
        save.addActionListener(e -> save());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.add(cancel);
        buttons.add(save);

        card.add(eyebrow);
        card.add(Box.createVerticalStrut(2));
        card.add(title);
        card.add(Box.createVerticalStrut(2));
        card.add(count);
        card.add(Box.createVerticalStrut(12));
        card.add(previewHolder);
        card.add(Box.createVerticalStrut(16));
        card.add(Theme.labeled("Outfit name", name));
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.labeled("Occasion", occasion));
        card.add(Box.createVerticalStrut(8));
        card.add(error);
        card.add(Box.createVerticalGlue());
        card.add(buttons);
        return card;
    }

    private List<ClothingItem> sortedSelection() {
        List<ClothingItem> list = new ArrayList<>(selected);
        List<String> order = Arrays.asList(ClothingItem.CATEGORIES);
        list.sort(Comparator.comparingInt((ClothingItem i) -> order.indexOf(i.getCategory())));
        return list;
    }

    /** Redraws the look from the current selection, so it always matches what is ticked. */
    private void refreshPreview() {
        previewHolder.removeAll();
        List<ClothingItem> items = sortedSelection();
        count.setText(items.isEmpty() ? "No pieces selected yet"
                : items.size() + (items.size() == 1 ? " piece selected" : " pieces selected"));

        if (items.isEmpty()) {
            previewHolder.add(new EmptyPreview(), BorderLayout.CENTER);
        } else {
            JPanel grid = new JPanel(new FlowGridLayout(86, 114, 10, 10));
            grid.setOpaque(false);
            for (ClothingItem item : items) {
                JPanel cell = new JPanel(new BorderLayout(0, 4));
                cell.setOpaque(false);
                cell.add(new ItemPicture(item, 14), BorderLayout.CENTER);
                JLabel cat = Theme.label(item.getCategory(), Theme.SMALL, Theme.MUTED);
                cat.setHorizontalAlignment(SwingConstants.CENTER);
                cell.add(cat, BorderLayout.SOUTH);
                grid.add(cell);
            }
            PagePanel page = new PagePanel();
            page.setLayout(new BorderLayout());
            page.add(grid, BorderLayout.NORTH);
            previewHolder.add(Theme.styleScroll(new JScrollPane(page)), BorderLayout.CENTER);
        }
        previewHolder.revalidate();
        previewHolder.repaint();
    }

    /** Shown before anything is picked: a faded photo with a short hint. */
    private static final class EmptyPreview extends JComponent {
        private final CoverImage photo = new CoverImage("/assets/images/wardrobe-neutral.jpg", 1000, 0.5, 0.45);

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 16, 16));
            if (photo.isAvailable()) photo.paint(g, 0, 0, w, h);
            else {
                g.setColor(Theme.SUBTLE);
                g.fillRect(0, 0, w, h);
            }
            g.setColor(new Color(255, 255, 255, 190));
            g.fillRect(0, 0, w, h);
            g.setColor(Theme.MUTED);
            g.setFont(Theme.BODY);
            FontMetrics fm = g.getFontMetrics();
            String[] lines = {"Tap pieces on the left", "to build your look"};
            int y = h / 2 - 4;
            for (String line : lines) {
                g.drawString(line, (w - fm.stringWidth(line)) / 2, y);
                y += fm.getHeight() + 2;
            }
            g.dispose();
        }
    }

    // ---------- saving ----------

    void save() {
        if (selected.isEmpty()) { error.setText("Choose at least one clothing item."); return; }
        if (name.getText().trim().isEmpty()) { error.setText("Enter an outfit name."); return; }
        String occ = Theme.chosen(occasion);
        if (occ == null) { error.setText("Please choose an occasion."); return; }
        try {
            outfits.add(new Outfit(name.getText(), occ, sortedSelection()));
            onDone.run();
        } catch (IllegalArgumentException ex) {
            error.setText(ex.getMessage());
        }
    }
}
