package com.aboushaheed.ebank.commons.events;

import com.aboushaheed.ebank.commons.enums.AccountStatus;

import java.math.BigDecimal;

public record AccountCreatedEvent(String accountId, BigDecimal initialBalance, String currency, AccountStatus status) {
}
