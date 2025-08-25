package com.bank.repositories;

import com.bank.models.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovementRepository extends JpaRepository<Movement, Long> {
    List<Movement> findByAccountAccountNumberAndDateBetween(
        String accountNumber, LocalDateTime startDate, LocalDateTime endDate);
}
