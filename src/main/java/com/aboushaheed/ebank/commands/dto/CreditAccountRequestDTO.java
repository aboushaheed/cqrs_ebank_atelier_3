package com.aboushaheed.ebank.commands.dto;

import java.math.BigDecimal;

public record CreditAccountRequestDTO(String accountId, BigDecimal amount, String currency) {
}
