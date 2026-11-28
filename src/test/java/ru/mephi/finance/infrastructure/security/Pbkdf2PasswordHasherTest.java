package ru.mephi.finance.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Pbkdf2PasswordHasherTest {

    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();

    @Test
    void generatesDifferentSalts() {
        assertNotEquals(hasher.newSalt(), hasher.newSalt());
    }

    @Test
    void matchesCorrectPassword() {
        String salt = hasher.newSalt();
        String hash = hasher.hash("secret123", salt);

        assertTrue(hasher.matches("secret123", salt, hash));
    }

    @Test
    void rejectsWrongPassword() {
        String salt = hasher.newSalt();
        String hash = hasher.hash("secret123", salt);

        assertFalse(hasher.matches("secret124", salt, hash));
    }

    @Test
    void saltChangesHash() {
        String first = hasher.hash("secret123", hasher.newSalt());
        String second = hasher.hash("secret123", hasher.newSalt());

        assertNotEquals(first, second);
    }
}
