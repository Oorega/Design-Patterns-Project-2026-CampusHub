
package com.campushub.presentation.viewmodel;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserItemInitialsEdgeCaseTest {

    private UserItem createUser(String name) {
        return new UserItem(
                "U1",
                "UNI001",
                name,
                "user@test.com",
                "01000000000",
                Role.STUDENT,
                UserStatus.ACTIVE,
                List.of()
        );
    }

    @Test
    void initialsReturnsQuestionMarkForEmptyName() {
        assertEquals("?", createUser("").initials());
    }

    @Test
    void initialsReturnsQuestionMarkForWhitespaceName() {
        assertEquals("?", createUser("   ").initials());
    }

    @Test
    void initialsReturnsFirstLetterForSingleWord() {
        assertEquals("S", createUser("Sara").initials());
    }
}
