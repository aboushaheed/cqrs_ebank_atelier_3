package com.aboushaheed.ebank.commands.aggregates;

import com.aboushaheed.ebank.commands.commands.AddAccountCommand;
import com.aboushaheed.ebank.commands.commands.CreditAccountCommand;
import com.aboushaheed.ebank.commands.commands.DebitAccountCommand;
import com.aboushaheed.ebank.commands.commands.UpdateAccountStatusCommand;
import com.aboushaheed.ebank.commons.enums.AccountStatus;
import com.aboushaheed.ebank.commons.events.AccountActivatedEvent;
import com.aboushaheed.ebank.commons.events.AccountCreatedEvent;
import com.aboushaheed.ebank.commons.events.AccountCreditedEvent;
import com.aboushaheed.ebank.commons.events.AccountDebitedEvent;
import com.aboushaheed.ebank.commons.events.AccountStatusUpdatedEvent;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

@Aggregate
@NoArgsConstructor
@Slf4j
public class AccountAggregate {

    private static final int MAX_DECIMALS = 2;
    private static final int MAX_INTEGER_DIGITS = 12;

    @AggregateIdentifier
    private String accountId;
    private BigDecimal balance;
    private String currency;
    private AccountStatus status;

    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        log.info("AddAccountCommand received for {}", command.getAccountId());
        requireValidAmount(command.getInitialBalance(), "Initial balance");
        if (command.getCurrency() == null || !command.getCurrency().matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be a 3-letter code");
        }
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getAccountId(),
                command.getInitialBalance(),
                command.getCurrency(),
                AccountStatus.CREATED));
        AggregateLifecycle.apply(new AccountActivatedEvent(
                command.getAccountId(),
                AccountStatus.ACTIVATED));
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        log.info("CreditAccountCommand received for {}", command.getAccountId());
        requireValidAmount(command.getAmount(), "Amount");
        requireActivated();
        requireSameCurrency(command.getCurrency());
        AggregateLifecycle.apply(new AccountCreditedEvent(
                command.getAccountId(),
                command.getAmount(),
                command.getCurrency()));
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        log.info("DebitAccountCommand received for {}", command.getAccountId());
        requireValidAmount(command.getAmount(), "Amount");
        requireActivated();
        requireSameCurrency(command.getCurrency());
        if (balance.compareTo(command.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient balance: " + balance);
        }
        AggregateLifecycle.apply(new AccountDebitedEvent(
                command.getAccountId(),
                command.getAmount(),
                command.getCurrency()));
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        log.info("UpdateAccountStatusCommand received for {}", command.getAccountId());
        if (command.getStatus() == null) {
            throw new IllegalArgumentException("Status is required");
        }
        if (command.getStatus() == status) {
            throw new IllegalStateException("Account is already " + status);
        }
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(
                command.getAccountId(),
                status,
                command.getStatus()));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        accountId = event.accountId();
        balance = event.initialBalance();
        currency = event.currency();
        status = event.status();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        status = event.status();
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        balance = balance.add(event.amount());
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        balance = balance.subtract(event.amount());
    }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        status = event.newStatus();
    }

    private void requireValidAmount(BigDecimal value, String label) {
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException(label + " must be positive");
        }
        long integerDigits = (long) value.precision() - value.scale();
        if (value.scale() > MAX_DECIMALS || integerDigits > MAX_INTEGER_DIGITS) {
            throw new IllegalArgumentException(label + " has too many digits");
        }
    }

    private void requireActivated() {
        if (status != AccountStatus.ACTIVATED) {
            throw new IllegalStateException("Account is not activated: " + status);
        }
    }

    private void requireSameCurrency(String requested) {
        if (!currency.equals(requested)) {
            throw new IllegalArgumentException("Account currency is " + currency);
        }
    }
}
