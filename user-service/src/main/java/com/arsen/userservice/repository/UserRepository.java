package com.arsen.userservice.repository;

import com.arsen.userservice.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
    Optional<User> findByAuthId(String authId);

    boolean existsByAuthId(String authId);
    boolean existsByEmail(String email);
}
