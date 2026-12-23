package outfitly.ui;

import outfitly.model.User;

/** Lets screens ask the main window to switch screens without knowing how it works. */
public interface Navigator {
    void showLogin();
    void showSignup();
    void showMain(User user);
}
