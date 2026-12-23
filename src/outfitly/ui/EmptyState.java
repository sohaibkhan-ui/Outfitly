package outfitly.ui;

import java.awt.*;
import javax.swing.*;

/** Friendly card shown when a list has nothing in it yet: a bundled photo, a short message and one action. */
final class EmptyState {
    private EmptyState() {}

    static JComponent create(String photo, double focusX, double focusY,
                             String title, String text, String buttonLabel, Runnable action) {
        RoundPanel card = new RoundPanel(24, Theme.SURFACE, Theme.BORDER).shadow();
        card.setLayout(new BorderLayout(28, 0));
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 28));

        CoverPanel image = new CoverPanel(photo, focusX, focusY, 18);
        image.setPreferredSize(new Dimension(260, 230));
        card.add(image, BorderLayout.WEST);

        JPanel textBox = new JPanel();
        textBox.setOpaque(false);
        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
        JLabel t = Theme.label(title, Theme.display(24), Theme.TEXT);
        String html = "<html><div style='width:340px'>" + text + "</div></html>";
        JLabel d = Theme.label(html, Theme.BODY, Theme.MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        d.setAlignmentX(Component.LEFT_ALIGNMENT);
        textBox.add(Box.createVerticalGlue());
        textBox.add(t);
        textBox.add(Box.createVerticalStrut(8));
        textBox.add(d);
        if (buttonLabel != null) {
            RoundButton b = RoundButton.filled(buttonLabel);
            b.addActionListener(e -> action.run());
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            textBox.add(Box.createVerticalStrut(18));
            textBox.add(b);
        }
        textBox.add(Box.createVerticalGlue());
        card.add(textBox, BorderLayout.CENTER);
        return card;
    }
}
