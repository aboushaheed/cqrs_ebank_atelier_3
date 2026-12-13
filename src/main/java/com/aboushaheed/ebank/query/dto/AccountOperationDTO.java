package com.aboushaheed.ebank.query.dto;

import com.aboushaheed.ebank.query.entities.AccountOperation;
import com.aboushaheed.ebank.query.entities.OperationType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@AllArgsConstructor
public class AccountOperationDTO {
    private final String id;
    private final Instant operationDate;
    private final BigDecimal amount;
    private final String currency;
    private final OperationType type;

    public static AccountOperationDTO from(AccountOperation operation) {
        return new AccountOperationDTO(operation.getId(), operation.getOperationDate(),
                operation.getAmount(), operation.getCurrency(), operation.getType());
    }
}
