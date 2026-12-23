package outfitly.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import outfitly.model.User;

/** Reads and writes the users table (accounts) and the small settings table (the remembered login). */
public final class UserDao {
    private final Database db;

    public UserDao(Database db) { this.db = db; }

    public boolean exists(String email) {
        try (PreparedStatement ps = db.connection().prepareStatement("SELECT 1 FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not look up the account.", e);
        }
    }

    public void insert(User u) {
        String sql = "INSERT INTO users (email, name, salt, password_hash, city, favorite_colors, created_at)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, u.getEmail());
            ps.setString(2, u.getName());
            ps.setString(3, u.getSalt());
            ps.setString(4, u.getPasswordHash());
            ps.setString(5, u.getCity());
            ps.setString(6, String.join(",", u.getFavoriteColors()));
            ps.setString(7, u.getCreatedAt().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not create the account.", e);
        }
    }

    /** The account with this email, or null. */
    public User find(String email) {
        String sql = "SELECT email, name, salt, password_hash, city, favorite_colors, created_at FROM users WHERE email = ?";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = new User(rs.getString("name"), rs.getString("email"), rs.getString("salt"),
                        rs.getString("password_hash"), LocalDateTime.parse(rs.getString("created_at")));
                u.setCity(rs.getString("city"));
                String colors = rs.getString("favorite_colors");
                List<String> list = new ArrayList<>();
                if (colors != null && !colors.isEmpty()) list.addAll(Arrays.asList(colors.split(",")));
                u.setFavoriteColors(list);
                return u;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the account.", e);
        }
    }

    /** Saves the editable profile fields (city and favourite colours). */
    public void updateProfile(User u) {
        String sql = "UPDATE users SET city = ?, favorite_colors = ? WHERE email = ?";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, u.getCity());
            ps.setString(2, String.join(",", u.getFavoriteColors()));
            ps.setString(3, u.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save your profile.", e);
        }
    }

    // ---------- settings (used to remember who is logged in) ----------

    public String getSetting(String key) {
        try (PreparedStatement ps = db.connection().prepareStatement("SELECT value FROM settings WHERE key = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("value") : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the settings.", e);
        }
    }

    /** Stores a setting; passing null removes it. */
    public void setSetting(String key, String value) {
        String sql = value == null ? "DELETE FROM settings WHERE key = ?"
                : "INSERT OR REPLACE INTO settings (key, value) VALUES (?, ?)";
        try (PreparedStatement ps = db.connection().prepareStatement(sql)) {
            ps.setString(1, key);
            if (value != null) ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the settings.", e);
        }
    }
}
