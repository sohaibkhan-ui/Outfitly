package outfitly.ui;

import java.awt.*;
import javax.swing.*;
import outfitly.model.ClothingItem;

/** A wardrobe grid card: the item's picture, its name, details and a favourite heart. */
class ItemCard extends RoundPanel {

    ItemCard(ClothingItem item, Runnable onFavorite) { this(item, onFavorite, null); }

    /** onOpen (may be null) runs when the card is clicked; the heart only toggles the favourite. */
    ItemCard(ClothingItem item, Runnable onFavorite, Runnable onOpen) {
        super(20, Theme.SURFACE, Theme.BORDER);
        shadow();
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 8, 10));

        add(new ItemPicture(item, 14), BorderLayout.CENTER);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Theme.label(item.getName(), Theme.BOLD, Theme.TEXT));
        text.add(Box.createVerticalStrut(2));
        String details = item.getCategory() + " \u00B7 " + item.getColor();
        if (!"All-season".equals(item.getSeason())) details += " \u00B7 " + item.getSeason();
        JLabel detailLabel = Theme.label(details, Theme.SMALL, Theme.MUTED);
        detailLabel.setToolTipText(item.getCategory() + " \u00B7 " + item.getColor() + " \u00B7 " + item.getSeason()
                + " \u00B7 " + item.getOccasion());
        text.add(detailLabel);

        JButton heart = heartButton(item.isFavorite());
        heart.setToolTipText(item.isFavorite() ? "Remove from favourites" : "Add to favourites");
        heart.addActionListener(e -> onFavorite.run());

        JPanel info = new JPanel(new BorderLayout(4, 0));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        info.add(text, BorderLayout.CENTER);
        info.add(heart, BorderLayout.EAST);
        add(info, BorderLayout.SOUTH);

        if (onOpen != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            java.awt.event.MouseAdapter open = new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) { onOpen.run(); }
            };
            addMouseListener(open);
            detailLabel.addMouseListener(open); // its tooltip would otherwise swallow the click
        }
    }

    static JButton heartButton(boolean on) {
        JButton heart = new JButton(on ? "\u2665" : "\u2661");
        heart.setFont(Theme.ui(Font.PLAIN, 21));
        heart.setForeground(on ? Theme.ACCENT : Theme.MUTED);
        heart.setBorderPainted(false);
        heart.setContentAreaFilled(false);
        heart.setFocusPainted(false);
        heart.setMargin(new Insets(0, 4, 0, 4));
        heart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return heart;
    }
}
