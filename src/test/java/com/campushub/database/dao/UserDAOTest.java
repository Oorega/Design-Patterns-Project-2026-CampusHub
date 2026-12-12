
package com.campushub.database.dao;

import com.campushub.database.model.User;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class UserDAOTest extends DatabaseTestBase {

    @Test
    void testUserDAO() throws SQLException {

        UserDAO userDAO = new UserDAO();

        String email = "test_" + System.currentTimeMillis() + "@example.com";
        String universityId = "TEST_" + System.currentTimeMillis();

        int userId = -1;

        try {
            // 1. Add a user
            userId = userDAO.addUser(
                    "Test User",
                    email,
                    universityId,
                    "01000000000",
                    "test_hash",
                    "STUDENT"
            );

            assertTrue(userId > 0);

            // 2. Retrieve user
            User user = userDAO.getUserById(userId);
            assertNotNull(user);

            assertNotNull(userDAO.getUserByEmail(email));
            assertNotNull(userDAO.getUserByUniversityId(universityId));

            // 3. Update user details
            assertTrue(userDAO.updateUser(
                    userId,
                    "Updated User",
                    email,
                    universityId,
                    "01111111111"
            ));

            // 4. Update password
            assertTrue(userDAO.updatePassword(userId, "new_hash"));

            // 5. Update account status
            assertTrue(userDAO.updateAccountStatus(userId, "SUSPENDED"));

            // 6. Update user type
            assertTrue(userDAO.updateUserType(userId, "FACULTY"));

            // 7. Check all users
            assertFalse(userDAO.getAllUsers().isEmpty());

            // 8. Delete user
            assertTrue(userDAO.deleteUser(userId));
            assertNull(userDAO.getUserById(userId));

        } finally {
            // Clean up if a test assertion fails
            if (userId > 0) {
                userDAO.deleteUser(userId);
            }
        }
    }
}
