package com.aboushaheed.ebank.query.handlers;

import com.aboushaheed.ebank.query.dto.AccountDTO;
import com.aboushaheed.ebank.query.dto.AccountOperationDTO;
import com.aboushaheed.ebank.query.dto.AccountStatementDTO;
import com.aboushaheed.ebank.query.queries.GetAccountStatementQuery;
import com.aboushaheed.ebank.query.queries.GetAllAccountsQuery;
import com.aboushaheed.ebank.query.repositories.AccountOperationRepository;
import com.aboushaheed.ebank.query.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryExecutionException;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AccountQueryHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;

    @QueryHandler
    public List<AccountDTO> handle(GetAllAccountsQuery query) {
        return accountRepository.findAll().stream()
                .map(AccountDTO::from)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @QueryHandler
    public AccountStatementDTO handle(GetAccountStatementQuery query) {
        AccountDTO account = accountRepository.findById(query.getAccountId())
                .map(AccountDTO::from)
                .orElseThrow(() -> new QueryExecutionException(
                        "Account not found: " + query.getAccountId(), null));
        List<AccountOperationDTO> operations = operationRepository
                .findByAccountIdOrderByOperationDateDesc(query.getAccountId()).stream()
                .map(AccountOperationDTO::from)
                .collect(Collectors.toCollection(ArrayList::new));
        return new AccountStatementDTO(account, operations);
    }
}
