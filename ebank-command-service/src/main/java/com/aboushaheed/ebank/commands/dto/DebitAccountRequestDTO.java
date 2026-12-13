package com.aboushaheed.ebank.commands.dto;

import java.math.BigDecimal;

public record DebitAccountRequestDTO(String accountId, BigDecimal amount, String currency) {
}
