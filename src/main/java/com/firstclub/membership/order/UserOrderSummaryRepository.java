package com.firstclub.membership.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface UserOrderSummaryRepository extends JpaRepository<UserOrderSummary, Long> {
    Optional<UserOrderSummary> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM UserOrderSummary u WHERE u.userId = :userId")
    Optional<UserOrderSummary> findByUserIdForUpdate(Long userId);
}
