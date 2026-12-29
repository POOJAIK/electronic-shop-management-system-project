package com.ecommerce.esmsproject1.repository;

import com.ecommerce.esmsproject1.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByUserIdOrderByCreatedAtDesc(Long id);
    Optional<Bill> findByIdAndUserId(Long id, Long userId);
}
