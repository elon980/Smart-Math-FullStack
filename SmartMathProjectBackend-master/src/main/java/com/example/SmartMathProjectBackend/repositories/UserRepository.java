package com.example.SmartMathProjectBackend.repositories;

import com.example.SmartMathProjectBackend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> getUserByEmailAndToken(String email, String token);

    Optional<User> findByEmail(String email);
    Optional<User> findByToken(String token);
}
