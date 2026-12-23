package outfitly.ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;

/** Lets the planner choose one of the saved outfits, each shown with the photos of its pieces. */
final class OutfitPickerDialog {
    private OutfitPickerDialog() {}

    /** Returns the chosen outfit, or null if the user cancelled. */
    static Outfit pick(Component parent, List<Outfit> outfits, String subtitle) {
        Outfit[] result = {null};
        JDialog d = Dialogs.dialog(parent, "Plan an outfit");

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(26, 28, 22, 28));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel title = Theme.label("Choose an outfit", Theme.display(22), Theme.TEXT);
        JLabel sub = Theme.label(subtitle, Theme.BODY, Theme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(sub);
        root.add(head, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        for (Outfit o : outfits) {
            RoundPanel row = new RoundPanel(16, Theme.SURFACE, Theme.BORDER);
            row.setLayout(new BorderLayout(16, 0));
            row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 14));

            JPanel thumbs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            thumbs.setOpaque(false);
            int shown = 0;
            for (ClothingItem item : o.getItems()) {
                if (shown++ == 4) break;
                thumbs.add(new ItemPicture(item, 54, 10));
            }
            row.add(thumbs, BorderLayout.WEST);

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            text.add(Box.createVerticalGlue());
            text.add(Theme.label(o.getName(), Theme.BOLD, Theme.TEXT));
            text.add(Theme.label(o.getOccasion(), Theme.SMALL, Theme.MUTED));
            text.add(Box.createVerticalGlue());
            row.add(text, BorderLayout.CENTER);

            RoundButton select = RoundButton.filled("Select").compact();
            select.addActionListener(e -> { result[0] = o; d.dispose(); });
            JPanel selectWrap = new JPanel(new GridBagLayout());
            selectWrap.setOpaque(false);
            selectWrap.add(select);
            row.add(selectWrap, BorderLayout.EAST);

            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            list.add(row);
            list.add(Box.createVerticalStrut(10));
        }
        JScrollPane scroll = Theme.styleScroll(new JScrollPane(list));
        scroll.setPreferredSize(new Dimension(500, Math.min(360, 76 * outfits.size() + 8)));
        root.add(scroll, BorderLayout.CENTER);

        RoundButton cancel = RoundButton.outlined("Cancel").compact();
        cancel.addActionListener(e -> d.dispose());
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        foot.setOpaque(false);
        foot.add(cancel);
        root.add(foot, BorderLayout.SOUTH);

        d.setContentPane(root);
        d.pack();
        d.setLocationRelativeTo(parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        d.setVisible(true);
        return result[0];
    }
}
