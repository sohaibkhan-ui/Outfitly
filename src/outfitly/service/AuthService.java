package outfitly.service;

import java.time.LocalDateTime;
import outfitly.db.UserDao;
import outfitly.model.User;

/**
 * Sign up, login, logout and the remembered session. Accounts are stored in the SQLite database;
 * passwords are stored only as a salted hash (see PasswordHasher).
 */
public class AuthService {

    private static final String SESSION_KEY = "session_email";

    private final UserDao dao;
    private User currentUser;

    public AuthService(UserDao dao) { this.dao = dao; }

    private static boolean validEmail(String email) {
        return email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$");
    }

    /** Creates an account and logs it in. Error messages match the Flutter app's form validation. */
    public User register(String name, String email, String password, String confirm) {
        name = name == null ? "" : name.trim();
        email = email == null ? "" : email.trim().toLowerCase();
        if (name.isEmpty()) throw new IllegalArgumentException("Enter your name");
        if (email.isEmpty()) throw new IllegalArgumentException("Enter your email");
        if (!validEmail(email)) throw new IllegalArgumentException("Enter a valid email");
        if (password == null || password.length() < 6) throw new IllegalArgumentException("At least 6 characters");
        if (!password.equals(confirm)) throw new IllegalArgumentException("Passwords do not match");
        if (dao.exists(email)) throw new IllegalArgumentException("An account with this email already exists.");

        String salt = PasswordHasher.newSalt();
        User user = new User(name, email, salt, PasswordHasher.hash(password, salt), LocalDateTime.now());
        dao.insert(user);
        startSession(user);
        return user;
    }

    public User login(String email, String password) {
        email = email == null ? "" : email.trim().toLowerCase();
        if (email.isEmpty()) throw new IllegalArgumentException("Enter your email");
        if (!validEmail(email)) throw new IllegalArgumentException("Enter a valid email");
        if (password == null || password.isEmpty()) throw new IllegalArgumentException("Enter your password");
        User user = dao.find(email);
        if (user == null || !PasswordHasher.matches(password, user.getSalt(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Incorrect email or password.");
        }
        startSession(user);
        return user;
    }

    private void startSession(User user) {
        currentUser = user;
        dao.setSetting(SESSION_KEY, user.getEmail()); // remembered, so the app opens straight to Home next time
    }

    /** The app's "gate": returns the user who was logged in when the app was last closed, or null. */
    public User restoreSession() {
        String email = dao.getSetting(SESSION_KEY);
        if (email == null) return null;
        User user = dao.find(email);
        if (user == null) {
            dao.setSetting(SESSION_KEY, null);
            return null;
        }
        currentUser = user;
        return user;
    }

    /** Saves the profile fields the user can change (city, favourite colours). */
    public void saveProfile(User user) { dao.updateProfile(user); }

    public void logout() {
        currentUser = null;
        dao.setSetting(SESSION_KEY, null);
    }

    public User getCurrentUser() { return currentUser; }
    /** True while someone is logged in (what the app's gate checks to choose Login or Home). */
    public boolean isLoggedIn() { return currentUser != null; }
}
