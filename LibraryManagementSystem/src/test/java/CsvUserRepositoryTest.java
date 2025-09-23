import com.robertrodarte.pq.interfaces.CsvUserRepository;
import com.robertrodarte.pq.records.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

/**
 * Unit testing
 */
public class CsvUserRepositoryTest {
    /**
     * Testing persistence for adding, finding, and removing user
     *
     * @param tempDir Temporary directory
     */
    @Test
    void addFindRemoveUser(@TempDir Path tempDir) {
        // Create user repository
        CsvUserRepository users = new CsvUserRepository(tempDir);

        // Create new user and add it to system
        User user = new User("Test", "test@email.com");
        users.addUser(user);

        // Ensure user exists in system
        assertNotNull(users.findByEmail("test@email.com"));


        // Remove the user from file system
        users.removeByEmail("test@email.com");

        // Ensure user is removed from system
        assertNull(users.findByEmail("test@email.com"));

    }

    /**
     * Testing duplicate emails, normalization of emails, and null/blank emails
     *
     * @param tempDir Temporary directory
     */
    @Test
    void emailValidation(@TempDir Path tempDir) {
        // Create user repository
        CsvUserRepository users = new CsvUserRepository(tempDir);

        // Test 1: Validate duplicate email throws error
        User user1 = new User("user1", "test1@email.com");
        User user2 = new User("user2", "test1@email.com");
        users.addUser(user1);
        assertThrows(IllegalStateException.class, () -> users.addUser(user2));

        // Test 2: Validate email gets normalized
        User user3 = new User("user3", " TestEmail2@email.com");
        users.addUser(user3);
        assertNotNull(users.findByEmail("testemail2@email.com"));

        // Test 3: Validate null email throws error
        User user4 = new User("user4", null);
        assertThrows(IllegalArgumentException.class, () -> users.addUser(user4));

        // Test 4: Validate blank email throws error
        User user5 = new User("user5", "");
        assertThrows(IllegalArgumentException.class, () -> users.addUser(user5));
    }
}
