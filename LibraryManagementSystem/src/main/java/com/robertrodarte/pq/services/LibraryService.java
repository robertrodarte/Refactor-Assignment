package com.robertrodarte.pq.services;

import com.robertrodarte.pq.interfaces.Transaction;
import com.robertrodarte.pq.records.BookCopy;
import com.robertrodarte.pq.records.User;
import com.robertrodarte.pq.records.Book;
import com.robertrodarte.pq.interfaces.BookRepository;
import com.robertrodarte.pq.interfaces.UserRepository;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Library service to handle the library operations
 */
public final class LibraryService {
    // Interfaces that library will utilize
    private final UserRepository users;
    private final BookRepository books;
    private final Period defaultLoanPeriod;

    /**
     * Constructor for the service
     *
     * @param users Implementation of UserRepository
     * @param books Implementation of Bookrepository
     */
    public LibraryService(UserRepository users, BookRepository books, Period loanPeriod) {
        this.users = Objects.requireNonNull(users);
        this.books = Objects.requireNonNull(books);
        this.defaultLoanPeriod = Objects.requireNonNullElse(loanPeriod, Period.ofDays(14));
    }

    // =================================================================================================================
    // User operations
    // =================================================================================================================

    /**
     * Register a user into the system
     *
     * @param name  Name of user
     * @param email Email of user
     */
    public synchronized User registerUser(String name, String email) {
        // Name and email validation before user creation
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null");
        }

        // Check if user already exists
        User user = users.findByEmail(email);
        if (user != null) {
            throw new IllegalStateException("User with email " + email + " already exists");
        }

        // Create user
        User newUser = new User(name, email);
        // Add user to system
        users.addUser(newUser);
        return newUser;
    }

    /**
     * Unregister a user from the system
     *
     * @param email Email of user to unregister
     */
    public synchronized void unregisterUser(String email) {
        // Validate email
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or blank");
        }

        // Ensure user exists
        User user = users.findByEmail(email);
        if (user == null) {
            throw new NoSuchElementException("User with email " + email + " not found");
        }

        // Remove user if present
        users.removeByEmail(email);
    }

    // =================================================================================================================
    // Book operations
    // =================================================================================================================

    /**
     * Register a new book into the system
     *
     * @param isbn   Isbn of book to register
     * @param title  Title of book to register
     * @param author Author of book to register
     */
    public synchronized Book registerBook(String isbn, String title, String author) {
        // Validation
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN cannot be null or empty");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be null or empty");
        }

        // Ensure book doesn't already exist
        if (books.getBookByIsbn(isbn) != null) {
            throw new IllegalStateException("Book with ISBN " + isbn + " already exists: " + books.getBookByIsbn(isbn));
        }

        // Grab a book id
        int id = books.allocateBookId();

        // Create new book
        Book book = new Book(
                id,
                isbn,
                title,
                author
        );

        books.addBook(book);
        return book;
    }

    /**
     * Unregister a book from the system
     *
     * @param isbn Isbn of book to unregister
     */
    public synchronized void unregisterBook(String isbn) {
        // Validate title
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("Isbn cannot be null or blank");
        }

        // Validate book exist
        Book book = books.getBookByIsbn(isbn);
        if (book == null) {
            throw new NoSuchElementException("Book with isbn " + isbn + " not found");
        }

        // Ensure a copy is not checked out
        List<BookCopy> copies = books.getCopiesByIsbn(isbn);
        if (copies != null) {
            for (BookCopy copy : copies) {
                if (copy.status() == BookCopy.Status.CHECKED_OUT) {
                    throw new IllegalStateException("Cannot remove book. At least one copy is checked out");
                }
            }
        }

        // Remove the book
        books.removeBook(book);
    }

    /**
     * Register a copy into the system
     *
     * @param isbn isbn of book to register a copy for
     * @return Registered copy
     */
    public synchronized BookCopy registerCopy(String isbn) {
        // Validate title
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("Isbn cannot be null or blank");
        }

        // Validate book exists
        Book book = books.getBookByIsbn(isbn);
        if (book == null) {
            throw new NoSuchElementException("Book with isbn " + isbn + " not found");
        }

        // Allocate an id for new copy
        int id = books.allocateCopyId();

        // Create new copy
        BookCopy bookCopy = new BookCopy(
                id,
                book.isbn(),
                BookCopy.Status.AVAILABLE,
                null,
                null
        );

        // Add copy to system
        books.addCopy(bookCopy);
        return bookCopy;
    }

    /**
     * Unregister a copy from the system
     *
     * @param copyId Id of copy to unregister
     */
    public synchronized void unregisterCopy(int copyId) {
        // Validation
        if (copyId < 0) {
            throw new IllegalArgumentException("copyId cannot be negative");
        }

        // Ensure copy exist
        BookCopy copy = books.getCopyById(copyId);
        if (copy == null) {
            throw new NoSuchElementException("Copy with id " + copyId + " not found");
        }

        // Ensure copy isn't checked out
        if (copy.status() == BookCopy.Status.CHECKED_OUT) {
            throw new IllegalStateException("Cannot remove checked out copy " + copyId);
        }

        // Remove copy from system
        books.removeCopy(copy);
    }

    /**
     * Checkouts a book by its title
     *
     * @param title     Title of book to check out
     * @param userEmail Email of user checking out book
     * @return The updated copy
     */
    public synchronized BookCopy checkoutByTitle(String title, String userEmail) {
        // Validation
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        if (userEmail == null || userEmail.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or blank");
        }

        // Ensure user exists
        if (users.findByEmail(userEmail) == null) {
            throw new NoSuchElementException("No user with email " + userEmail);
        }

        // Find available copy
        BookCopy copy = books.getCopyByTitle(title);
        if (copy == null || copy.status() != BookCopy.Status.AVAILABLE) {
            throw new NoSuchElementException("No available copy for " + title);
        }

        // Get dates for checkout and due
        LocalDate now = LocalDate.now();
        LocalDate due = now.plus(defaultLoanPeriod);

        // Create an updated copy with new info
        BookCopy updatedCopy = new BookCopy(
                copy.id(),
                copy.isbn(),
                BookCopy.Status.CHECKED_OUT,
                userEmail,
                due
        );

        // Update the original copy with new info
        books.updateBookCopy(updatedCopy);
        // Return the updated copy
        return updatedCopy;
    }

    /**
     * Check in a copy
     *
     * @param copyId Id of copy to check in
     */
    public synchronized BookCopy checkIn(int copyId) {
        // Validation
        if (copyId < 0) {
            throw new IllegalArgumentException("Copy id cannot be negative");
        }

        // Get the current copy with id and ensure it exists
        BookCopy copy = books.getCopyById(copyId);
        if (copy == null) {
            throw new NoSuchElementException("No copy with id " + copyId);
        }

        // Ensure copy isn't already checked in
        if (copy.status() == BookCopy.Status.AVAILABLE) {
            throw new IllegalStateException("Copy is already checked in " + copyId);
        }

        // Create an updated copy with new info
        BookCopy updatedCopy = new BookCopy(
                copy.id(),
                copy.isbn(),
                BookCopy.Status.AVAILABLE,
                null,
                null
        );

        // Update current copy with new info
        books.updateBookCopy(updatedCopy);
        return books.getCopyById(updatedCopy.id());
    }

    /**
     * Runs a transaction
     *
     * @param transaction Type of transaction to run
     */
    public synchronized void process(Transaction transaction) {
        // Validation
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }

        // Execute transactio
        transaction.apply(this);
    }
}
