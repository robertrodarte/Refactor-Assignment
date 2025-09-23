package com.robertrodarte.pq.interfaces;

import com.robertrodarte.pq.services.LibraryService;

/**
 * Borrow implementation of transaction
 */
public final class BorrowTransaction implements Transaction {
    private final String title;
    private final String email;

    /**
     * Constructor for wrapper
     *
     * @param title Title of copy to borrow
     * @param email Email of user making transaction
     */
    public BorrowTransaction(String title, String email) {
        this.title = title;
        this.email = email;
    }

    /**
     * Wrapper function to check out a copy
     *
     * @param service Holds book operation logic
     */
    @Override
    public void apply(LibraryService service) {
        service.checkoutByTitle(title, email);
    }
}

