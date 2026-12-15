package com.wqms.repository;

import com.wqms.model.Complaint;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, Integer> {
    List<Complaint> findByUserIdOrderByCreatedAtDesc(int userId);
    List<Complaint> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);
    long countByUserId(int userId);
    long countByUserIdAndStatus(int userId, String status);
}
