package outfitly;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import outfitly.db.Database;
import outfitly.db.UserDao;
import outfitly.model.ClothingItem;
import outfitly.model.User;

/** Small helpers shared by the unit tests. Every test works on its own throw-away in-memory database. */
public final class TestSupport {
    private TestSupport() {}

    public static Database memoryDb() {
        try {
            return Database.openInMemory();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not open the test database. Is sqlite-jdbc on the Build Path?", e);
        }
    }

    /** Inserts an account row directly (clothes and outfits need an owner because of the foreign keys). */
    public static User addUser(Database db, String email) {
        User u = new User("Test " + email, email, "c2FsdA==", "aGFzaA==", LocalDateTime.now());
        new UserDao(db).insert(u);
        return u;
    }

    public static ClothingItem item(String name, String category) {
        return new ClothingItem(name, category, "Black", "All-season", "Casual", null, "");
    }

    /** Runs a "SELECT COUNT(*) ..." style query and returns the number. */
    public static int count(Database db, String sql) throws SQLException {
        try (Statement st = db.connection().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
