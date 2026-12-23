package outfitly.ui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import outfitly.model.ClothingItem;

/** The item details page: big photo, all the item's information, and Favourite / Edit / Delete actions. */
final class ItemDetailsPanel extends JPanel {

    ItemDetailsPanel(ClothingItem item, Runnable onBack, Runnable onFavorite, Runnable onEdit, Runnable onDelete) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(30, 36, 32, 36));

        RoundButton back = RoundButton.outlined("\u2039  Back to wardrobe").compact();
        back.addActionListener(e -> onBack.run());
        add(Theme.rowLeft(0, back), BorderLayout.NORTH);

        RoundPanel card = new RoundPanel(24, Theme.SURFACE, Theme.BORDER).shadow();
        card.setLayout(new BorderLayout(34, 0));
        card.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 30));

        ItemPicture photo = new ItemPicture(item, 18);
        photo.setPreferredSize(new Dimension(360, 440));
        card.add(photo, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel eyebrow = Theme.eyebrow(item.getCategory(), Theme.ACCENT);
        JLabel title = Theme.label(item.getName(), Theme.display(30), Theme.TEXT);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(eyebrow);
        info.add(Box.createVerticalStrut(6));
        info.add(title);
        info.add(Box.createVerticalStrut(18));

        info.add(row("Colour", colourValue(item.getColor())));
        info.add(row("Season", Theme.label(item.getSeason(), Theme.BODY, Theme.TEXT)));
        info.add(row("Occasion", Theme.label(item.getOccasion(), Theme.BODY, Theme.TEXT)));
        int worn = item.getWornCount();
        info.add(row("Worn", Theme.label(worn + (worn == 1 ? " time" : " times"), Theme.BODY, Theme.TEXT)));
        info.add(row("Added", Theme.label(item.getCreatedAt().format(
                DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)), Theme.BODY, Theme.TEXT)));

        String notes = item.getNotes() == null ? "" : item.getNotes().trim();
        if (!notes.isEmpty()) {
            info.add(Box.createVerticalStrut(16));
            JLabel nl = Theme.label("Notes", Theme.SMALL_BOLD, Theme.MUTED);
            nl.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(nl);
            info.add(Box.createVerticalStrut(4));
            String html = "<html><div style='width:300px'>" + notes.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;").replace("\n", "<br>") + "</div></html>";
            JLabel nt = Theme.label(html, Theme.BODY, Theme.TEXT);
            nt.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(nt);
        }
        info.add(Box.createVerticalGlue());
        info.add(Box.createVerticalStrut(22));

        RoundButton fav = RoundButton.outlined(item.isFavorite() ? "\u2665  In favourites" : "\u2661  Add to favourites").compact();
        fav.addActionListener(e -> onFavorite.run());
        RoundButton edit = RoundButton.filled("Edit item").compact();
        edit.addActionListener(e -> onEdit.run());
        RoundButton delete = RoundButton.danger("Delete").compact();
        delete.addActionListener(e -> onDelete.run());
        info.add(Theme.rowLeft(8, fav, edit, delete));

        card.add(info, BorderLayout.CENTER);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(card, BorderLayout.NORTH);
        add(holder, BorderLayout.CENTER);
    }

    private static JComponent colourValue(String colour) {
        JComponent dot = new JComponent() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.colorOf(colour));
                g.fillOval(0, 1, 16, 16);
                g.setColor(new Color(0, 0, 0, 50));
                g.drawOval(0, 1, 16, 16);
                g.dispose();
            }
        };
        Dimension d = new Dimension(18, 18);
        dot.setPreferredSize(d);
        dot.setMaximumSize(d);
        return Theme.rowLeft(8, dot, Theme.label(colour, Theme.BODY, Theme.TEXT));
    }

    /** One "label ..... value" line with a thin divider under it. */
    private static JComponent row(String label, JComponent value) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(11, 0, 11, 0)));
        JLabel l = Theme.label(label, Theme.SMALL_BOLD, Theme.MUTED);
        l.setPreferredSize(new Dimension(96, l.getPreferredSize().height));
        p.add(l, BorderLayout.WEST);
        p.add(value, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }
}
