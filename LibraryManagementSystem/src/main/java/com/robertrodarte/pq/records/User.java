package com.robertrodarte.pq.records;

/**
 * Record for user objects
 *
 * @param name  Name of user
 * @param email Email of user
 */
public record User(
        // Initialize
        String name,
        String email
) {
}
