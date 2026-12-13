package com.aboushaheed.ebank.commons.events;

import java.math.BigDecimal;

public record AccountDebitedEvent(String accountId, BigDecimal amount, String currency) {
}
