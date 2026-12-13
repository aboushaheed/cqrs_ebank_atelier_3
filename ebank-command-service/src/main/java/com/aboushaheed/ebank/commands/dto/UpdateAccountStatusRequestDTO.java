package com.aboushaheed.ebank.commands.dto;

import com.aboushaheed.ebank.commons.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(String accountId, AccountStatus status) {
}
