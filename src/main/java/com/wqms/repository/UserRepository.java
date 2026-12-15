package com.wqms.repository;

import com.wqms.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmailAndActiveTrue(String email);
    boolean existsByEmail(String email);
    long countByActiveTrue();
}
