package outfitly.ui;

import java.awt.*;
import javax.swing.*;
import outfitly.model.User;
import outfitly.service.AuthService;

public class SignupScreen extends JPanel {

    public SignupScreen(AuthService auth, Navigator nav) {
        setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JTextField name = Theme.field("Your name");
        JTextField email = Theme.field("Email address");
        PasswordInput pass = new PasswordInput("At least 6 characters");
        PasswordInput confirm = new PasswordInput("Repeat your password");
        JLabel error = Theme.label(" ", Theme.SMALL, Theme.ERROR);
        error.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundButton create = AuthLayout.primary("Create account");

        Runnable doSignup = () -> {
            try {
                User u = auth.register(name.getText(), email.getText(), pass.getText(), confirm.getText());
                name.setText("");
                email.setText("");
                pass.setText("");
                confirm.setText("");
                error.setText(" ");
                nav.showMain(u);
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        };
        create.addActionListener(e -> doSignup.run());
        confirm.getField().addActionListener(e -> doSignup.run());

        JButton toLogin = AuthLayout.link("Already have an account? Log in");
        toLogin.addActionListener(e -> nav.showLogin());

        form.add(Theme.labeled("Full name", name));
        form.add(Box.createVerticalStrut(14));
        form.add(Theme.labeled("Email", email));
        form.add(Box.createVerticalStrut(14));
        form.add(Theme.labeled("Password", pass));
        form.add(Box.createVerticalStrut(14));
        form.add(Theme.labeled("Confirm password", confirm));
        form.add(Box.createVerticalStrut(8));
        form.add(error);
        form.add(Box.createVerticalStrut(10));
        form.add(create);
        form.add(Box.createVerticalStrut(18));
        form.add(toLogin);

        add(AuthLayout.build("Get started", "Create account", "Start building your digital wardrobe.",
                form, "/assets/images/wardrobe-boutique.jpg", 0.5, 0.35, nav::showLogin), BorderLayout.CENTER);
    }
}
