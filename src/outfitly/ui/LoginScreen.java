package outfitly.ui;

import java.awt.*;
import javax.swing.*;
import outfitly.model.User;
import outfitly.service.AuthService;

public class LoginScreen extends JPanel {

    public LoginScreen(AuthService auth, Navigator nav) {
        setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JTextField email = Theme.field("Email address");
        PasswordInput pass = new PasswordInput("Password");
        JLabel error = Theme.label(" ", Theme.SMALL, Theme.ERROR);
        error.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundButton login = AuthLayout.primary("Log in");

        Runnable doLogin = () -> {
            try {
                User u = auth.login(email.getText(), pass.getText());
                pass.setText("");
                error.setText(" ");
                nav.showMain(u);
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        };
        login.addActionListener(e -> doLogin.run());
        email.addActionListener(e -> doLogin.run());
        pass.getField().addActionListener(e -> doLogin.run());

        JButton toSignup = AuthLayout.link("New here? Create an account");
        toSignup.addActionListener(e -> nav.showSignup());

        form.add(Theme.labeled("Email", email));
        form.add(Box.createVerticalStrut(16));
        form.add(Theme.labeled("Password", pass));
        form.add(Box.createVerticalStrut(10));
        form.add(error);
        form.add(Box.createVerticalStrut(10));
        form.add(login);
        form.add(Box.createVerticalStrut(20));
        form.add(toSignup);

        add(AuthLayout.build("Welcome back", "Log in", "Open your wardrobe and plan your next look.",
                form, "/assets/images/login-fashion.jpg", 0.5, 0.75), BorderLayout.CENTER);
    }
}
