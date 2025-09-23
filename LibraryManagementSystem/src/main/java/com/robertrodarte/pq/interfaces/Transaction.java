package com.robertrodarte.pq.interfaces;

import com.robertrodarte.pq.services.LibraryService;

/**
 * Interface for transaction wrappers
 */
public interface Transaction {
    void apply(LibraryService service);
}


