package com.dominos.orders.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders_cash_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CashSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "username")
    private String userName;

    @Column(name = "opened_at", nullable = false)
    private LocalDateTime openedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "initial_amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal initialAmount;

    @Column(name = "expected_amount", precision = 10, scale = 2)
    private BigDecimal expectedAmount;

    @Column(name = "actual_amount", precision = 10, scale = 2)
    private BigDecimal actualAmount;

    @Column(name = "difference", precision = 10, scale = 2)
    private BigDecimal difference;

    @Column(name = "total_sales", precision = 10, scale = 2)
    private BigDecimal totalSales;

    @Column(name = "total_taxes", precision = 10, scale = 2)
    private BigDecimal totalTaxes;

    @Column(name = "total_refunds", precision = 10, scale = 2)
    private BigDecimal totalRefunds;

    @Column(name = "cash_payments", precision = 10, scale = 2)
    private BigDecimal cashPayments;

    @Column(name = "card_payments", precision = 10, scale = 2)
    private BigDecimal cardPayments;

    @Column(name = "status", nullable = false)
    private String status; // OPEN, CLOSED

    @Column(name = "notes")
    private String notes;

    @Column(name = "closed_by")
    private Long closedBy;

    @OneToMany(mappedBy = "cashSession", cascade = CascadeType.ALL)
    private List<Order> orders;

    public CashSession(Long id) {
        this.id = id;
    }
}
