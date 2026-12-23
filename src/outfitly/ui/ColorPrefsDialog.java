package outfitly.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;
import outfitly.model.ClothingItem;

/** "My Style": the user picks the colours they love to wear. Starts empty; nothing is pre-selected. */
final class ColorPrefsDialog {
    private ColorPrefsDialog() {}

    /** Returns the chosen colours, or null if the user cancelled. */
    static List<String> choose(Component parent, List<String> current) {
        AtomicReference<List<String>> result = new AtomicReference<>();
        List<String> picked = new ArrayList<>(current);
        JDialog d = Dialogs.dialog(parent, "My Style");

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));

        JLabel title = Theme.label("My Style", Theme.display(22), Theme.TEXT);
        JLabel sub = Theme.label("Choose the colours you love to wear.", Theme.BODY, Theme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(4));
        root.add(sub);
        root.add(Box.createVerticalStrut(16));

        JPanel grid = new JPanel(new GridLayout(0, 4, 8, 8));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String c : ClothingItem.COLORS) {
            RoundButton chip = RoundButton.chip(c);
            chip.setActive(picked.contains(c));
            chip.addActionListener(e -> {
                if (picked.contains(c)) picked.remove(c); else picked.add(c);
                chip.setActive(picked.contains(c));
            });
            grid.add(chip);
        }
        root.add(grid);
        root.add(Box.createVerticalStrut(22));

        RoundButton cancel = RoundButton.outlined("Cancel").compact();
        RoundButton save = RoundButton.filled("Save").compact();
        cancel.addActionListener(e -> d.dispose());
        save.addActionListener(e -> { result.set(picked); d.dispose(); });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.add(cancel);
        buttons.add(save);
        root.add(buttons);

        d.setContentPane(root);
        d.pack();
        d.setLocationRelativeTo(parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        d.setVisible(true);
        return result.get();
    }
}
