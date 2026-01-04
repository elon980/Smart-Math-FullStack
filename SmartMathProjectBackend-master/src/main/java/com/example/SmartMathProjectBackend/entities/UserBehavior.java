package com.example.SmartMathProjectBackend.entities;

import com.example.SmartMathProjectBackend.entities.superClasses.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserBehavior extends BaseEntity {

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column
    private Double successRateAddSub;

    @Column
    private Double successRateMultDev;
    @Column
    private Double successRateEq;

    @Column
    private Double successRateAddition;

    @Column
    private Double successRateSubtraction;

    @Column
    private Double successRateMultiplication;

    @Column
    private Double successRateDivision;

    @Column
    private Integer avgStreak;

    @Column
    private Double avgResponseTime;

    @Column
    private Integer clusterId;
}