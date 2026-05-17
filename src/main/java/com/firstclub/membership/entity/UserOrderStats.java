package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_order_stats")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserOrderStats {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stats_id")
    private Long statsId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "order_count")
    @Builder.Default
    private Integer orderCount = 0;

    @Column(name = "total_order_value")
    @Builder.Default
    private BigDecimal totalOrderValue = BigDecimal.ZERO;

    @Column(name = "last_order_date")
    private LocalDate lastOrderDate;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
