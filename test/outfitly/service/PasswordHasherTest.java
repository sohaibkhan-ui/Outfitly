package outfitly.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    void correctPasswordMatches() {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("secret1", salt);
        assertTrue(PasswordHasher.matches("secret1", salt, hash));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("secret1", salt);
        assertFalse(PasswordHasher.matches("secret2", salt, hash));
    }

    @Test
    void hashIsNeverThePasswordItself() {
        String hash = PasswordHasher.hash("secret1", PasswordHasher.newSalt());
        assertNotEquals("secret1", hash);
        assertFalse(hash.contains("secret1"));
    }

    @Test
    void sameSaltAndPasswordAlwaysGiveTheSameHash() {
        String salt = PasswordHasher.newSalt();
        assertEquals(PasswordHasher.hash("secret1", salt), PasswordHasher.hash("secret1", salt));
    }

    @Test
    void everyAccountGetsADifferentSalt() {
        assertNotEquals(PasswordHasher.newSalt(), PasswordHasher.newSalt());
    }

    @Test
    void differentSaltsGiveDifferentHashesForTheSamePassword() {
        String a = PasswordHasher.hash("secret1", PasswordHasher.newSalt());
        String b = PasswordHasher.hash("secret1", PasswordHasher.newSalt());
        assertNotEquals(a, b);
    }
}
