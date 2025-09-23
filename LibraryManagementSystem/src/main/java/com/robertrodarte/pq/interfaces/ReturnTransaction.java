package com.robertrodarte.pq.interfaces;

import com.robertrodarte.pq.services.LibraryService;

/**
 * Return implementation of transaction
 */
public final class ReturnTransaction implements Transaction {
    public final int copyId;

    /**
     * Constructor for wrapper
     *
     * @param copyId Id of copy to check in
     */
    public ReturnTransaction(int copyId) {
        this.copyId = copyId;
    }

    /**
     * Wrapper function to check in a book
     *
     * @param service Holds book operation logic
     */
    @Override
    public void apply(LibraryService service) {
        service.checkIn(copyId);
    }
}
