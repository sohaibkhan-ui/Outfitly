package outfitly.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A registered person using the app (the "User" actor).
 * The password is never stored: only a random salt and the salted hash (see PasswordHasher).
 */
public class User {
    private final String name;
    private final String email;
    private final String salt;
    private final String passwordHash;
    private final LocalDateTime createdAt;
    private String city = "";
    private final List<String> favoriteColors = new ArrayList<>();

    public User(String name, String email, String salt, String passwordHash, LocalDateTime createdAt) {
        this.name = name;
        this.email = email;
        this.salt = salt;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getSalt() { return salt; }
    public String getPasswordHash() { return passwordHash; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    /** City used for weather-aware suggestions. Empty until the user sets it. */
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city == null ? "" : city.trim(); }

    /** Colours the user loves to wear. Empty until the user chooses some. */
    public List<String> getFavoriteColors() { return Collections.unmodifiableList(favoriteColors); }
    public void setFavoriteColors(List<String> colors) {
        favoriteColors.clear();
        if (colors != null) favoriteColors.addAll(colors);
    }
}
