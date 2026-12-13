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
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

class AccountAggregateTest {

    private static final String ID = "account-1";
    private static final AccountCreatedEvent CREATED =
            new AccountCreatedEvent(ID, new BigDecimal("1000"), "MAD", AccountStatus.CREATED);
    private static final AccountActivatedEvent ACTIVATED =
            new AccountActivatedEvent(ID, AccountStatus.ACTIVATED);
    private static final AccountStatusUpdatedEvent SUSPENDED =
            new AccountStatusUpdatedEvent(ID, AccountStatus.ACTIVATED, AccountStatus.SUSPENDED);

    private FixtureConfiguration<AccountAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
    }

    @Test
    void createsAndActivatesAccount() {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand(ID, new BigDecimal("1000"), "MAD"))
                .expectEvents(CREATED, ACTIVATED);
    }

    @Test
    void rejectsNonPositiveInitialBalance() {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand(ID, BigDecimal.ZERO, "MAD"))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "mad", "DIRHAM"})
    void rejectsInvalidCurrency(String currency) {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand(ID, new BigDecimal("1000"), currency))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void creditsActivatedAccount() {
        fixture.given(CREATED, ACTIVATED)
                .when(new CreditAccountCommand(ID, new BigDecimal("500"), "MAD"))
                .expectEvents(new AccountCreditedEvent(ID, new BigDecimal("500"), "MAD"));
    }

    @Test
    void rejectsCreditOnSuspendedAccount() {
        fixture.given(CREATED, ACTIVATED, SUSPENDED)
                .when(new CreditAccountCommand(ID, new BigDecimal("500"), "MAD"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "0", "0.001", "1E+1000000000", "1E-1000000000", "1000000000000"})
    void rejectsInvalidAmount(String amount) {
        fixture.given(CREATED, ACTIVATED)
                .when(new CreditAccountCommand(ID, new BigDecimal(amount), "MAD"))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsOperationInAnotherCurrency() {
        fixture.given(CREATED, ACTIVATED)
                .when(new CreditAccountCommand(ID, new BigDecimal("500"), "EUR"))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void debitsUpToBalanceRebuiltFromHistory() {
        fixture.given(CREATED, ACTIVATED, new AccountCreditedEvent(ID, new BigDecimal("500"), "MAD"))
                .when(new DebitAccountCommand(ID, new BigDecimal("1500"), "MAD"))
                .expectEvents(new AccountDebitedEvent(ID, new BigDecimal("1500"), "MAD"));
    }

    @Test
    void rejectsDebitAboveBalance() {
        fixture.given(CREATED, ACTIVATED, new AccountDebitedEvent(ID, new BigDecimal("600"), "MAD"))
                .when(new DebitAccountCommand(ID, new BigDecimal("401"), "MAD"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void updatesStatus() {
        fixture.given(CREATED, ACTIVATED)
                .when(new UpdateAccountStatusCommand(ID, AccountStatus.SUSPENDED))
                .expectEvents(SUSPENDED);
    }

    @Test
    void rejectsUnchangedStatus() {
        fixture.given(CREATED, ACTIVATED)
                .when(new UpdateAccountStatusCommand(ID, AccountStatus.ACTIVATED))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }
}
