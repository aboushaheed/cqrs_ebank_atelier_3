package com.aboushaheed.ebank.query.handlers;

import com.aboushaheed.ebank.commons.enums.AccountStatus;
import com.aboushaheed.ebank.commons.events.AccountActivatedEvent;
import com.aboushaheed.ebank.commons.events.AccountCreatedEvent;
import com.aboushaheed.ebank.commons.events.AccountCreditedEvent;
import com.aboushaheed.ebank.commons.events.AccountDebitedEvent;
import com.aboushaheed.ebank.commons.events.AccountStatusUpdatedEvent;
import com.aboushaheed.ebank.query.entities.Account;
import com.aboushaheed.ebank.query.entities.AccountOperation;
import com.aboushaheed.ebank.query.entities.OperationType;
import com.aboushaheed.ebank.query.queries.GetAccountStatementQuery;
import com.aboushaheed.ebank.query.repositories.AccountOperationRepository;
import com.aboushaheed.ebank.query.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AccountEventHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    @EventHandler
    public void on(AccountCreatedEvent event, EventMessage<AccountCreatedEvent> message) {
        log.info("Projecting AccountCreatedEvent for {}", event.accountId());
        accountRepository.save(Account.builder()
                .id(event.accountId())
                .balance(event.initialBalance())
                .currency(event.currency())
                .status(event.status())
                .createdAt(message.getTimestamp())
                .build());
    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        log.info("Projecting AccountActivatedEvent for {}", event.accountId());
        updateStatus(event.accountId(), event.status());
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        log.info("Projecting AccountStatusUpdatedEvent for {}", event.accountId());
        updateStatus(event.accountId(), event.newStatus());
    }

    @EventHandler
    public void on(AccountCreditedEvent event, EventMessage<AccountCreditedEvent> message) {
        log.info("Projecting AccountCreditedEvent for {}", event.accountId());
        Account account = findAccount(event.accountId());
        account.setBalance(account.getBalance().add(event.amount()));
        recordOperation(account, OperationType.CREDIT, event.amount(), event.currency(), message);
    }

    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage<AccountDebitedEvent> message) {
        log.info("Projecting AccountDebitedEvent for {}", event.accountId());
        Account account = findAccount(event.accountId());
        account.setBalance(account.getBalance().subtract(event.amount()));
        recordOperation(account, OperationType.DEBIT, event.amount(), event.currency(), message);
    }

    private void recordOperation(Account account, OperationType type, BigDecimal amount,
                                 String currency, EventMessage<?> message) {
        AccountOperation operation = operationRepository.save(AccountOperation.builder()
                .id(message.getIdentifier())
                .operationDate(message.getTimestamp())
                .type(type)
                .amount(amount)
                .currency(currency)
                .account(account)
                .build());
        queryUpdateEmitter.emit(GetAccountStatementQuery.class,
                query -> query.getAccountId().equals(account.getId()),
                operation);
    }

    private void updateStatus(String accountId, AccountStatus status) {
        findAccount(accountId).setStatus(status);
    }

    private Account findAccount(String accountId) {
        return accountRepository.findById(accountId).orElseThrow();
    }
}
