package com.firstclub.membership.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface OrderRecordRepository extends JpaRepository<OrderRecord, Long> {
    List<OrderRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT COALESCE(SUM(o.discountAmount), 0) FROM OrderRecord o WHERE o.userId = :userId")
    BigDecimal sumDiscountAmountByUserId(Long userId);
}
