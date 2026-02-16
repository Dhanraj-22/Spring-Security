package com.blog.authapp.repositories;

import com.blog.authapp.Dtos.UserDto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.blog.authapp.Entity.User;

public interface UserRepo extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email);


   Optional<User> findByEmail(String email);
}
