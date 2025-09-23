package com.robertrodarte.pq.interfaces;

import com.robertrodarte.pq.records.User;

/**
 * Abstracted methods for User class
 */
public interface UserRepository {
    /**
     * Add a new user to file mgmt system
     *
     * @param user User to add
     */
    void addUser(User user);

    /**
     * Remove a user from file mgmt system using their email
     *
     * @param email Email belonging to user to remove
     */
    void removeByEmail(String email);

    /**
     * Find a user by email
     *
     * @param email Email belonging to user
     * @return User with param email
     */
    User findByEmail(String email);
}
