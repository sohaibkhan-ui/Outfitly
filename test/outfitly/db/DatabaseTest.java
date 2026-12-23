package outfitly.db;

import static org.junit.jupiter.api.Assertions.*;
import static outfitly.TestSupport.*;

import java.io.File;
import java.nio.file.Files;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outfitly.model.ClothingItem;
import outfitly.model.Outfit;

class DatabaseTest {
    private Database db;

    @BeforeEach
    void open() { db = memoryDb(); }

    @AfterEach
    void close() { db.close(); }

    @Test
    @DisplayName("all six tables are created the first time the database is opened")
    void schemaIsCreated() throws Exception {
        List<String> tables = new ArrayList<>();
        try (Statement st = db.connection().createStatement();
             ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type = 'table'")) {
            while (rs.next()) tables.add(rs.getString(1));
        }
        for (String t : new String[]{"users", "clothing_items", "outfits", "outfit_items", "planner", "settings"}) {
            assertTrue(tables.contains(t), "missing table " + t);
        }
    }

    @Test
    @DisplayName("foreign keys are switched on (SQLite has them off by default)")
    void foreignKeysAreOn() throws Exception {
        assertEquals(1, count(db, "PRAGMA foreign_keys"));
    }

    @Test
    @DisplayName("a clothing item cannot belong to an account that does not exist")
    void foreignKeyIsEnforced() {
        assertThrows(DataAccessException.class,
                () -> new ClothingDao(db).insert("nobody@test.com", item("Ghost", "Top")));
    }

    @Test
    @DisplayName("deleting an account deletes all of its data (cascade)")
    void deletingAUserCascades() throws Exception {
        addUser(db, "a@test.com");
        ClothingItem tee = item("Tee", "Top");
        new ClothingDao(db).insert("a@test.com", tee);
        Outfit outfit = new Outfit("Look", "Casual", List.of(tee));
        new OutfitDao(db).insert("a@test.com", outfit);
        new PlannerDao(db).put("a@test.com", java.time.LocalDate.now(), outfit.getId());
        assertEquals(1, count(db, "SELECT COUNT(*) FROM outfit_items"));

        try (Statement st = db.connection().createStatement()) {
            st.executeUpdate("DELETE FROM users WHERE email = 'a@test.com'");
        }
        assertEquals(0, count(db, "SELECT COUNT(*) FROM clothing_items"));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM outfits"));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM outfit_items"));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM planner"));
    }

    @Test
    @DisplayName("a transaction that fails is rolled back completely")
    void failedTransactionRollsBack() throws Exception {
        assertThrows(DataAccessException.class, () -> db.transaction(c -> {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("INSERT INTO settings (key, value) VALUES ('k', 'v')");
            }
            throw new SQLException("boom");
        }));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM settings"));
    }

    @Test
    @DisplayName("data written to a database file is still there after closing and reopening it")
    void fileDatabaseKeepsItsData() throws Exception {
        File file = Files.createTempFile("outfitly-test", ".db").toFile();
        try {
            Database first = Database.openFile(file.getAbsolutePath());
            addUser(first, "keep@test.com");
            first.close();

            Database second = Database.openFile(file.getAbsolutePath()); // opening again must not fail or wipe anything
            assertNotNull(new UserDao(second).find("keep@test.com"));
            second.close();
        } finally {
            file.delete();
        }
    }
}
