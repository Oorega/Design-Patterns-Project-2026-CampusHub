
package com.campushub.services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashReturnsExpectedFormat() {
        String hashed = PasswordHasher.hash("MyPassword123");

        assertNotNull(hashed);
        assertTrue(hashed.startsWith("pbkdf2$120000$"));

        String[] parts = hashed.split("\\$");
        assertEquals(4, parts.length);
    }

    @Test
    void hashDoesNotReturnOriginalPassword() {
        String password = "MyPassword123";

        String hashed = PasswordHasher.hash(password);

        assertNotEquals(password, hashed);
        assertFalse(hashed.contains(password));
    }

    @Test
    void samePasswordProducesDifferentHashesBecauseOfSalt() {
        String firstHash = PasswordHasher.hash("MyPassword123");
        String secondHash = PasswordHasher.hash("MyPassword123");

        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void verifyAcceptsCorrectPassword() {
        String password = "MyPassword123";
        String hashed = PasswordHasher.hash(password);

        assertTrue(PasswordHasher.verify(password, hashed));
    }

    @Test
    void verifyRejectsIncorrectPassword() {
        String hashed = PasswordHasher.hash("MyPassword123");

        assertFalse(PasswordHasher.verify("WrongPassword", hashed));
    }

    @Test
    void verifyRejectsNullPassword() {
        String hashed = PasswordHasher.hash("MyPassword123");

        assertFalse(PasswordHasher.verify(null, hashed));
    }

    @Test
    void verifyRejectsNullStoredHash() {
        assertFalse(PasswordHasher.verify("MyPassword123", null));
    }

    @Test
    void verifyRejectsInvalidFormat() {
        assertFalse(PasswordHasher.verify("password", "invalid-hash"));
    }

    @Test
    void verifyRejectsWrongAlgorithmPrefix() {
        assertFalse(PasswordHasher.verify(
                "password", "sha256$120000$c2FsdA==$aGFzaA=="
        ));
    }

    @Test
    void verifyRejectsHashWithWrongNumberOfParts() {
        assertFalse(PasswordHasher.verify(
                "password", "pbkdf2$120000$only-three"
        ));
    }
}
