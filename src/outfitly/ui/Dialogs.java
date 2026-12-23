package outfitly.ui;

import java.awt.*;
import java.awt.event.KeyEvent;
import javax.swing.*;

/** Message, confirmation and text-input dialogs in the app's own style (replaces plain JOptionPane boxes). */
final class Dialogs {
    private Dialogs() {}

    static void info(Component parent, String title, String message) {
        JDialog d = dialog(parent, title);
        RoundButton ok = RoundButton.filled("OK").compact();
        ok.addActionListener(e -> d.dispose());
        d.getRootPane().setDefaultButton(ok);
        show(d, parent, body(title, message, null, ok));
    }

    /** Returns true if the user pressed the confirm button. */
    static boolean confirm(Component parent, String title, String message, String confirmLabel) {
        boolean[] result = {false};
        JDialog d = dialog(parent, title);
        RoundButton cancel = RoundButton.outlined("Cancel").compact();
        RoundButton yes = RoundButton.filled(confirmLabel).compact();
        cancel.addActionListener(e -> d.dispose());
        yes.addActionListener(e -> { result[0] = true; d.dispose(); });
        show(d, parent, body(title, message, null, cancel, yes));
        return result[0];
    }

    /** Asks for one line of text. Returns the trimmed text, or null if cancelled. */
    static String input(Component parent, String title, String message, String initial, String hint) {
        String[] result = {null};
        JDialog d = dialog(parent, title);
        JTextField field = Theme.field(hint);
        field.setText(initial == null ? "" : initial);
        RoundButton cancel = RoundButton.outlined("Cancel").compact();
        RoundButton save = RoundButton.filled("Save").compact();
        cancel.addActionListener(e -> d.dispose());
        Runnable submit = () -> { result[0] = field.getText().trim(); d.dispose(); };
        save.addActionListener(e -> submit.run());
        field.addActionListener(e -> submit.run());
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) { field.requestFocusInWindow(); }
        });
        show(d, parent, body(title, message, field, cancel, save));
        return result[0];
    }

    // ---------- building blocks ----------

    static JDialog dialog(Component parent, String title) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setResizable(false);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return d;
    }

    private static JPanel body(String title, String message, JComponent extra, JButton... buttons) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));

        JLabel t = Theme.label(title, Theme.display(20), Theme.TEXT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        String html = "<html><div style='width:320px'>" + message.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\n", "<br>") + "</div></html>";
        JLabel m = Theme.label(html, Theme.BODY, Theme.MUTED);
        m.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(10));
        p.add(m);
        if (extra != null) {
            p.add(Box.createVerticalStrut(16));
            p.add(extra);
        }
        p.add(Box.createVerticalStrut(22));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JButton b : buttons) row.add(b);
        p.add(row);
        return p;
    }

    private static void show(JDialog d, Component parent, JPanel content) {
        d.setContentPane(content);
        d.pack();
        d.setLocationRelativeTo(parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        d.setVisible(true);
    }
}
