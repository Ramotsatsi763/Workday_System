package com.workday.workday.Repositories;

import com.workday.workday.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // find user by email (used for login)
    Optional<User> findByEmail(String email);
    Optional<User> findByToken(String token);
}
