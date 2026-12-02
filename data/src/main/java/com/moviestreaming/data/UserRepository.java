package com.moviestreaming.data;

import com.moviestreaming.data.model.UserAccount;

import java.util.Optional;

public interface UserRepository {

    Optional<UserAccount> findByEmail(String email);

    Optional<UserAccount> findById(int id);

    UserAccount save(String email, String passwordHash, String passwordSalt, String role);

    boolean existsByEmail(String email);
}
