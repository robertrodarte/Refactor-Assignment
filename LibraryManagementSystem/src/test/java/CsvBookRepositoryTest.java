import com.robertrodarte.pq.interfaces.CsvBookRepository;
import com.robertrodarte.pq.records.Book;
import com.robertrodarte.pq.records.BookCopy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Unit testing
 */
public class CsvBookRepositoryTest {
    /**
     * Validate add, find, and remove for books
     * Validate add, find, remove, and update for copies
     *
     * @param tempDir Temporary directory
     */
    @Test
    void crudBookAndCopy(@TempDir Path tempDir) {
        // Create book repository
        CsvBookRepository books = new CsvBookRepository(tempDir);

        // Create a book
        int bookId = books.allocateBookId();
        String bookIsbn = "Test ISBN";
        String bookTitle = "Test Title";
        String bookAuthor = "Test Author";
        Book book = new Book(bookId, bookIsbn, bookTitle, bookAuthor);

        // Test 1 and 2: Validate add and find for book
        books.addBook(book);
        assertNotNull(books.getBookByIsbn(bookIsbn));
        assertNotNull(books.getBookByTitle(bookTitle));

        // Create a copy
        int copyId = books.allocateCopyId();
        BookCopy.Status copyStatus = BookCopy.Status.AVAILABLE;
        BookCopy copy = new BookCopy(copyId, bookIsbn, copyStatus, null, null);

        // Test 3: Validate add and find for copy
        books.addCopy(copy);
        assertNotNull(books.getCopyByTitle(bookTitle));
        assertNotNull(books.getCopyById(copyId));

        // Test 4: Validate fields prior to update
        BookCopy myCopy = books.getCopyById(copyId);
        assertEquals(copyStatus, myCopy.status());
        assertNull(myCopy.holderEmail());
        assertNull(myCopy.dueDate());

        // Create an updated copy
        LocalDate due = LocalDate.now().plusDays(14);
        String holders_email = "holder@email.com";
        BookCopy.Status updatedStatus = BookCopy.Status.CHECKED_OUT;
        BookCopy updatedCopy = new BookCopy(copy.id(), copy.isbn(), updatedStatus, holders_email, due);

        // Test 5: Validate fields after update
        books.updateBookCopy(updatedCopy);
        BookCopy updated = books.getCopyById(copy.id());
        assertEquals(updatedStatus, updated.status());
        assertEquals(holders_email, updated.holderEmail());
        assertEquals(due, updated.dueDate());

        // Test 6: Remove copy and validate
        books.removeCopy(copy);
        assertNull(books.getCopyByTitle(bookTitle));
        assertNull(books.getCopyById(copyId));

        // Test 7: Remove book and validate
        books.removeBook(book);
        assertNull(books.getBookByIsbn(bookIsbn));
        assertNull(books.getBookByTitle(bookTitle));
    }

    /**
     * Validate the creation of multiple copies from one book
     * Validate the ids are correct for multiple copies
     *
     * @param tempDir Temporary Directory
     */
    @Test
    void multipleCopiesAndId(@TempDir Path tempDir) {
        // Create book repository
        CsvBookRepository books = new CsvBookRepository(tempDir);

        // Create and add a book
        int bookId = books.allocateBookId();
        String bookIsbn = "Test ISBN";
        String bookTitle = "Test Title";
        String bookAuthor = "Test Author";
        Book book = new Book(bookId, bookIsbn, bookTitle, bookAuthor);
        books.addBook(book);

        // Create 10 copies
        for (int i = 0; i < 10; i++) {
            BookCopy copy = new BookCopy(
                    books.allocateCopyId(),
                    bookIsbn,
                    BookCopy.Status.AVAILABLE,
                    null,
                    null
            );
            books.addCopy(copy);
        }

        // Test 1: Validate all copies were created
        List<BookCopy> copies = books.getCopiesByIsbn(bookIsbn);
        assertEquals(10, copies.size());

        // Test 2: Validate copy ids
        int i = 1;
        for (BookCopy c : copies) {
            assertEquals(i, c.id());
            i++;
        }
    }
}
