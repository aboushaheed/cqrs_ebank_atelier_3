package com.aboushaheed.ebank.commands.dto;

import java.math.BigDecimal;

public record AddAccountRequestDTO(BigDecimal initialBalance, String currency) {
}
