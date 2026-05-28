package com.firstclub.membership.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_order_summary")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UserOrderSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false)
    private int orderCount = 0;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalOrderValue = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDate windowStartDate;

    private String cohortId;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
