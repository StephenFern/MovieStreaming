package com.moviestreaming.data.model;

/**
 * Internal account record. Never crosses the RMI boundary directly -
 * {@code com.moviestreaming.common.api.UserDTO} is the safe projection
 * (no password hash/salt).
 */
public class UserAccount {

    private final int id;
    private final String email;
    private final String passwordHash;
    private final String passwordSalt;
    private final String role;

    public UserAccount(int id, String email, String passwordHash, String passwordSalt, String role) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPasswordSalt() {
        return passwordSalt;
    }

    public String getRole() {
        return role;
    }
}
