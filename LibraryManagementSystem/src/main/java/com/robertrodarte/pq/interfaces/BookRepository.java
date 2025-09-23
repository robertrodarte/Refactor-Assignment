package com.robertrodarte.pq.interfaces;

import com.robertrodarte.pq.records.Book;
import com.robertrodarte.pq.records.BookCopy;

import java.util.List;

/**
 * Abstracted methods for Book class
 */
public interface BookRepository {

    /**
     * Add a book to the file mgmt system
     *
     * @param book Book to add
     */
    void addBook(Book book);

    /**
     * Get a book by its title
     *
     * @param title Title of book
     * @return Book with param title
     */
    Book getBookByTitle(String title);

    /**
     * Remove a book from file mgmt system
     *
     * @param book Book to remove
     */
    void removeBook(Book book);

    /**
     * Add a copy to file mgmt system
     *
     * @param copy Copy to add
     */
    void addCopy(BookCopy copy);

    /**
     * Remove a copy from the file mgmt system
     *
     * @param copy Copy to remove
     */
    void removeCopy(BookCopy copy);

    /**
     * Get an available copy from the book title
     *
     * @param title Title of copy to get
     * @return An available copy
     */
    BookCopy getCopyByTitle(String title);

    /**
     * Get a copy by its ID
     *
     * @param copyId Id of copy to get
     * @return Copy with param id
     */
    BookCopy getCopyById(int copyId);

    /**
     * Update a stored copy with a new copy
     *
     * @param updatedCopy New copy to replace old copy
     */
    void updateBookCopy(BookCopy updatedCopy);

    /**
     * Allocate an id for new books
     *
     * @return An allocated id
     */
    int allocateBookId();

    /**
     * Allocate an id for new copies
     *
     * @return An allocated id
     */
    int allocateCopyId();

    /**
     * Get book using isbn
     *
     * @param isbn Isbn of book to get
     * @return Book with param isbn
     */
    Book getBookByIsbn(String isbn);

    /**
     * Get a list of copies using isbn
     *
     * @param isbn Isbn of copies to get
     * @return List of copies with param isbn
     */
    List<BookCopy> getCopiesByIsbn(String isbn);
}
