import com.robertrodarte.pq.interfaces.*;
import com.robertrodarte.pq.records.Book;
import com.robertrodarte.pq.records.BookCopy;
import com.robertrodarte.pq.records.User;
import com.robertrodarte.pq.services.LibraryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.Period;
import java.util.NoSuchElementException;

/**
 * Unit Testing
 */
public class LibraryServiceTest {

    private static LibraryService newService(Path dir) {
        BookRepository books = new CsvBookRepository(dir);
        UserRepository users = new CsvUserRepository(dir);
        return new LibraryService(users, books, Period.ofDays(7)); // custom loan period for test
    }

    /**
     * Validates null and blank arguments for users, books, and copies
     *
     * @param tempDir Temporary Directory
     */
    @Test
    void validateUserBookAndCopiesArgs(@TempDir Path tempDir) {
        // Create service
        LibraryService service = newService(tempDir);

        // Test 1: Validate Register
        // User
        assertThrows(IllegalArgumentException.class, () -> service.registerUser("", "test@email.com"));
        assertThrows(IllegalArgumentException.class, () -> service.registerUser(null, "test@email.com"));
        assertThrows(IllegalArgumentException.class, () -> service.registerUser("user", ""));
        assertThrows(IllegalArgumentException.class, () -> service.registerUser("user", null));

        // Book
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerBook("", "Test Title", "Test Author")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerBook(null, "Test Title", "Test Author")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerBook("Test ISBN", "", "Test Author")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerBook("Test ISBN", null, "Test Author")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerBook("Test ISBN", "Test Title", "")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerBook("Test ISBN", "Test Title", null)
        );

        // Copies
        assertThrows(IllegalArgumentException.class, () -> service.registerCopy(""));
        assertThrows(IllegalArgumentException.class, () -> service.registerCopy(null));

        // Test 2: Validate unregister
        // User
        assertThrows(IllegalArgumentException.class, () -> service.unregisterUser(""));
        assertThrows(IllegalArgumentException.class, () -> service.unregisterUser(null));

        // Book
        assertThrows(IllegalArgumentException.class, () -> service.unregisterBook(""));
        assertThrows(IllegalArgumentException.class, () -> service.unregisterBook(null));

        // Copy
        assertThrows(IllegalArgumentException.class, () -> service.unregisterCopy(-1));
    }

    /**
     * Validate unregistered transaction commands
     *
     * @param tempDir Results Directory
     */
    @Test
    void validateUnregisteredTransactions(@TempDir Path tempDir) {
        // Create service
        LibraryService service = newService(tempDir);

        // Register
        User user = service.registerUser("user1", "test@email.com");
        Book book = service.registerBook("Test ISBN", "Test Title", "Test Author");
        BookCopy copy = service.registerCopy("Test ISBN");

        // Test 1: Validate transaction args
        assertThrows(IllegalArgumentException.class, () -> service.process(null));

        // Test 2: Validate borrowing unregistered copy
        Transaction borrow1 = new BorrowTransaction("Unregistered", user.email());
        assertThrows(NoSuchElementException.class, () -> service.process(borrow1));

        // Test 3: Validate borrowing with unregistered user
        Transaction borrow2 = new BorrowTransaction(book.title(), "unregistered@email.com");
        assertThrows(NoSuchElementException.class, () -> service.process(borrow2));

        // Test 4: Validate returning unregistered copy
        Transaction return2 = new ReturnTransaction(10);
        assertThrows(NoSuchElementException.class, () -> service.process(return2));
    }

    /**
     * Validates register/unregister and check in/check out
     *
     * @param tempDir Temporary Directory
     */
    @Test
    void validateTransactionCmds(@TempDir Path tempDir) {
        // Create service
        LibraryService service = newService(tempDir);

        // Register
        User user = service.registerUser("user1", "test@email.com");
        Book book = service.registerBook("Test ISBN", "Test Title", "Test Author");
        BookCopy copy = service.registerCopy("Test ISBN");

        // Test 1: Validate successful check out
        BookCopy checkedOut = service.checkoutByTitle(book.title(), user.email());
        assertEquals(BookCopy.Status.CHECKED_OUT, checkedOut.status());

        // Test 2: Validate failure to unregister checked out copy
        assertThrows(IllegalStateException.class, () -> service.unregisterCopy(checkedOut.id()));

        // Test 3: Validate failure to unregister book if copies exists
        assertThrows(IllegalStateException.class, () -> service.unregisterBook(checkedOut.isbn()));

        // Test 4: Validate successful check in
        BookCopy checkedIn = service.checkIn(checkedOut.id());
        assertEquals(BookCopy.Status.AVAILABLE, checkedIn.status());
    }

    /**
     * Validate duplicates throw errors for users and books
     *
     * @param tempDir Temporary Directory
     */
    @Test
    void validateDuplicates(@TempDir Path tempDir) {
        // Create service
        LibraryService service = newService(tempDir);

        // Test 1
        service.registerUser("user1", "test@email.com");
        assertThrows(IllegalStateException.class, () -> service.registerUser("user1", "test@email.com"));

        // Test 2
        service.registerBook("Test ISBN", "Test Title", "Test Author");
        assertThrows(
                IllegalStateException.class,
                () -> service.registerBook("Test ISBN", "Test Title", "Test Author")
        );
    }
}
