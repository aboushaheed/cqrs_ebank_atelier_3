package com.aboushaheed.ebank.query.dto;

import com.aboushaheed.ebank.commons.enums.AccountStatus;
import com.aboushaheed.ebank.query.entities.Account;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@AllArgsConstructor
public class AccountDTO {
    private final String id;
    private final BigDecimal balance;
    private final String currency;
    private final AccountStatus status;
    private final Instant createdAt;

    public static AccountDTO from(Account account) {
        return new AccountDTO(account.getId(), account.getBalance(), account.getCurrency(),
                account.getStatus(), account.getCreatedAt());
    }
}
