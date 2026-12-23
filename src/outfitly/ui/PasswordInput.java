package outfitly.ui;

import java.awt.*;
import javax.swing.*;

/** A password field with a Show / Hide button inside it (the visibility toggle from the Flutter app). */
final class PasswordInput extends JPanel {
    private final JPasswordField field;
    private final JButton toggle = new JButton("Show");
    private final char hiddenEcho;
    private boolean shown;

    PasswordInput(String hint) {
        super(null);
        setOpaque(false);
        field = Theme.password(hint, 58);
        hiddenEcho = field.getEchoChar();

        toggle.setFont(Theme.SMALL_BOLD);
        toggle.setForeground(Theme.MUTED);
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setFocusPainted(false);
        toggle.setMargin(new Insets(0, 0, 0, 0));
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.setToolTipText("Show or hide the password");
        toggle.addActionListener(e -> setShown(!shown));

        add(toggle);   // added first, so it is drawn on top of the field
        add(field);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));
    }

    void setShown(boolean show) {
        shown = show;
        field.setEchoChar(show ? (char) 0 : hiddenEcho);
        toggle.setText(show ? "Hide" : "Show");
        field.requestFocusInWindow();
    }

    boolean isShown() { return shown; }
    JPasswordField getField() { return field; }
    String getText() { return new String(field.getPassword()); }
    void setText(String t) { field.setText(t); }

    @Override public Dimension getPreferredSize() { return field.getPreferredSize(); }
    @Override public Dimension getMinimumSize() { return field.getMinimumSize(); }

    @Override public void doLayout() {
        field.setBounds(0, 0, getWidth(), getHeight());
        toggle.setBounds(getWidth() - 58, 4, 50, getHeight() - 8);
    }
}
