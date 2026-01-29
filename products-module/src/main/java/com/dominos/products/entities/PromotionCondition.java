package com.dominos.products.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products_promotion_conditions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionCondition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id", nullable = false)
    private Promotion promotion;

    @Column(name = "condition_type", nullable = false)
    private String conditionType; // MIN_QUANTITY, MIN_AMOUNT, SPECIFIC_DAY, TIME_RANGE, USER_TYPE

    @Column(name = "condition_field")
    private String conditionField;

    @Column(name = "operator")
    private String operator; // EQUALS, GREATER_THAN, LESS_THAN, BETWEEN, IN

    @Column(name = "condition_value")
    private String conditionValue;

    @Column(name = "numeric_value", precision = 10, scale = 2)
    private BigDecimal numericValue;

    @Column(name = "is_required")
    private Boolean isRequired;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
