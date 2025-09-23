package com.robertrodarte.pq.records;

/**
 * Record for book object
 *
 * @param id     Unique id of book for file mgmt
 * @param isbn   Isbn of book
 * @param title  Title of book
 * @param author Author of book
 */
public record Book(
        // Initialize
        int id,
        String isbn,
        String title,
        String author
) {
}
