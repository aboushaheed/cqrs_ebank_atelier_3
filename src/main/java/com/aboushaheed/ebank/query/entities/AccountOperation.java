package com.aboushaheed.ebank.query.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountOperation {
    @Id
    private String id;
    private Instant operationDate;
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;
    private String currency;
    @Enumerated(EnumType.STRING)
    private OperationType type;
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Account account;
}
