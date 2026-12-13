package com.aboushaheed.ebank.query.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AccountStatementDTO {
    private final AccountDTO account;
    private final List<AccountOperationDTO> operations;
}
