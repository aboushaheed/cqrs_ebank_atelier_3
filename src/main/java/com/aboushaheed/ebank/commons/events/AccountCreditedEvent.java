package com.aboushaheed.ebank.commons.events;

import java.math.BigDecimal;

public record AccountCreditedEvent(String accountId, BigDecimal amount, String currency) {
}
