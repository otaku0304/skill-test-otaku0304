package com.zosh.model;

import com.zosh.domain.WithdrawalStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class Withdrawal {
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Id
    private Long id;

    private WithdrawalStatus status;

    private BigDecimal amount;

    @ManyToOne
    private User user;

    private LocalDateTime date;
}
