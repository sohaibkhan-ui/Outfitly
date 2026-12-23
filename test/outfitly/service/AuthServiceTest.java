package outfitly.service;

import static org.junit.jupiter.api.Assertions.*;
import static outfitly.TestSupport.*;

import java.io.File;
import java.nio.file.Files;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import outfitly.db.Database;
import outfitly.db.UserDao;
import outfitly.model.User;

class AuthServiceTest {
    private Database db;
    private UserDao dao;
    private AuthService auth;

    @BeforeEach
    void setUp() {
        db = memoryDb();
        dao = new UserDao(db);
        auth = new AuthService(dao);
    }

    @AfterEach
    void tearDown() { db.close(); }

    private User register() { return auth.register("Sohaib Khan", "Sohaib@Test.com", "secret1", "secret1"); }

    // ---------- sign up ----------

    @Test
    void registerCreatesTheAccountAndLogsIn() {
        User u = register();
        assertEquals("Sohaib Khan", u.getName());
        assertEquals("sohaib@test.com", u.getEmail(), "email is stored in lower case");
        assertTrue(auth.isLoggedIn());
        assertNotNull(dao.find("sohaib@test.com"), "the account is in the database");
    }

    @Test
    @DisplayName("the password is stored only as a salted hash, never as text")
    void passwordIsHashed() throws Exception {
        register();
        try (Statement st = db.connection().createStatement();
             ResultSet rs = st.executeQuery("SELECT password_hash, salt FROM users")) {
            assertTrue(rs.next());
            assertNotEquals("secret1", rs.getString(1));
            assertFalse(rs.getString(1).contains("secret1"));
            assertFalse(rs.getString(2).isEmpty(), "a salt is stored");
        }
    }

    @Test
    void registerValidatesTheForm() {
        assertEquals("Enter your name",
                assertThrows(IllegalArgumentException.class, () -> auth.register(" ", "a@b.com", "secret1", "secret1")).getMessage());
        assertEquals("Enter your email",
                assertThrows(IllegalArgumentException.class, () -> auth.register("A", "", "secret1", "secret1")).getMessage());
        assertEquals("Enter a valid email",
                assertThrows(IllegalArgumentException.class, () -> auth.register("A", "not-an-email", "secret1", "secret1")).getMessage());
        assertEquals("At least 6 characters",
                assertThrows(IllegalArgumentException.class, () -> auth.register("A", "a@b.com", "123", "123")).getMessage());
        assertEquals("Passwords do not match",
                assertThrows(IllegalArgumentException.class, () -> auth.register("A", "a@b.com", "secret1", "secret2")).getMessage());
    }

    @Test
    void invalidSignUpSavesNothing() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> auth.register("A", "a@b.com", "123", "123"));
        assertEquals(0, count(db, "SELECT COUNT(*) FROM users"));
    }

    @Test
    void duplicateEmailIsRejectedEvenWithDifferentCase() {
        register();
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> auth.register("Other", "SOHAIB@test.com", "secret1", "secret1"));
        assertTrue(e.getMessage().contains("already exists"));
    }

    // ---------- login / logout ----------

    @Test
    void loginWorksWithTheRightPassword() {
        register();
        auth.logout();
        User u = auth.login("sohaib@test.com", "secret1");
        assertEquals("Sohaib Khan", u.getName());
        assertTrue(auth.isLoggedIn());
    }

    @Test
    void loginIsNotCaseSensitiveForTheEmail() {
        register();
        auth.logout();
        assertNotNull(auth.login("  SOHAIB@TEST.COM ", "secret1"));
    }

    @Test
    void wrongPasswordAndUnknownEmailGiveTheSameMessage() {
        register();
        auth.logout();
        String wrongPassword = assertThrows(IllegalArgumentException.class, () -> auth.login("sohaib@test.com", "nope123")).getMessage();
        String unknownEmail = assertThrows(IllegalArgumentException.class, () -> auth.login("ghost@test.com", "secret1")).getMessage();
        assertEquals("Incorrect email or password.", wrongPassword);
        assertEquals(wrongPassword, unknownEmail);
        assertFalse(auth.isLoggedIn());
    }

    @Test
    void loginValidatesEmptyFields() {
        assertEquals("Enter your email", assertThrows(IllegalArgumentException.class, () -> auth.login("", "x")).getMessage());
        assertEquals("Enter a valid email", assertThrows(IllegalArgumentException.class, () -> auth.login("abc", "x")).getMessage());
        assertEquals("Enter your password", assertThrows(IllegalArgumentException.class, () -> auth.login("a@b.com", "")).getMessage());
    }

    @Test
    void logoutEndsTheSession() {
        register();
        auth.logout();
        assertFalse(auth.isLoggedIn());
        assertNull(auth.getCurrentUser());
    }

    // ---------- remembered session (the app's gate) ----------

    @Test
    @DisplayName("after a restart the logged-in user is remembered")
    void sessionIsRestoredAfterARestart() {
        register();
        AuthService restarted = new AuthService(new UserDao(db));
        User back = restarted.restoreSession();
        assertNotNull(back);
        assertEquals("sohaib@test.com", back.getEmail());
        assertTrue(restarted.isLoggedIn());
    }

    @Test
    void nobodyIsRestoredAfterLoggingOut() {
        register();
        auth.logout();
        assertNull(new AuthService(new UserDao(db)).restoreSession());
    }

    @Test
    void nobodyIsRestoredOnAFreshDatabase() {
        assertNull(auth.restoreSession());
    }

    // ---------- profile ----------

    @Test
    void cityAndFavouriteColoursArePersisted() {
        User u = register();
        u.setCity("Lahore");
        u.setFavoriteColors(List.of("Navy", "Beige"));
        auth.saveProfile(u);

        User loaded = new AuthService(new UserDao(db)).login("sohaib@test.com", "secret1");
        assertEquals("Lahore", loaded.getCity());
        assertEquals(List.of("Navy", "Beige"), loaded.getFavoriteColors());
    }

    @Test
    void aNewAccountStartsWithAnEmptyProfile() {
        User u = register();
        assertEquals("", u.getCity());
        assertTrue(u.getFavoriteColors().isEmpty());
    }

    // ---------- real file ----------

    @Test
    @DisplayName("an account created in the database file still works after the app is closed and reopened")
    void accountSurvivesReopeningTheFile() throws Exception {
        File file = Files.createTempFile("outfitly-auth", ".db").toFile();
        try {
            Database first = Database.openFile(file.getAbsolutePath());
            new AuthService(new UserDao(first)).register("Haris", "haris@test.com", "secret1", "secret1");
            first.close();

            Database second = Database.openFile(file.getAbsolutePath());
            AuthService again = new AuthService(new UserDao(second));
            assertEquals("Haris", again.restoreSession().getName());
            assertEquals("Haris", again.login("haris@test.com", "secret1").getName());
            second.close();
        } finally {
            file.delete();
        }
    }
}
