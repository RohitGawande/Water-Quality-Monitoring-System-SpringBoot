package com.wqms.repository;

import com.wqms.model.Admin;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Integer> {
    boolean existsByEmail(String email);
    Optional<Admin> findByEmailAndActiveTrue(String email);
}
