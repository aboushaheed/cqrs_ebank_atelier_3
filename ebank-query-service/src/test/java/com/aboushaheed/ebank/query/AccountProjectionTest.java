package com.aboushaheed.ebank.query;

import com.aboushaheed.ebank.commons.enums.AccountStatus;
import com.aboushaheed.ebank.commons.events.AccountActivatedEvent;
import com.aboushaheed.ebank.commons.events.AccountCreatedEvent;
import com.aboushaheed.ebank.commons.events.AccountCreditedEvent;
import com.aboushaheed.ebank.commons.events.AccountDebitedEvent;
import com.aboushaheed.ebank.query.controllers.AccountQueryController;
import com.aboushaheed.ebank.query.dto.AccountStatementDTO;
import com.aboushaheed.ebank.query.entities.AccountOperation;
import com.aboushaheed.ebank.query.entities.OperationType;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@ActiveProfiles("test")
class AccountProjectionTest {

    @Autowired
    private EventGateway eventGateway;
    @Autowired
    private AccountQueryController queryController;

    @Test
    void projectsOperationsAndStreamsThem() {
        String id = UUID.randomUUID().toString();
        eventGateway.publish(
                new AccountCreatedEvent(id, new BigDecimal("1000"), "MAD", AccountStatus.CREATED),
                new AccountActivatedEvent(id, AccountStatus.ACTIVATED));
        await().atMost(Duration.ofSeconds(10)).ignoreExceptions()
                .until(() -> statement(id).getAccount().getStatus() == AccountStatus.ACTIVATED);

        List<AccountOperation> streamed = new CopyOnWriteArrayList<>();
        var subscription = queryController.watch(id).subscribe(streamed::add);
        eventGateway.publish(new AccountCreditedEvent(id, new BigDecimal("500"), "MAD"));
        eventGateway.publish(new AccountDebitedEvent(id, new BigDecimal("200"), "MAD"));

        await().atMost(Duration.ofSeconds(10)).until(() -> streamed.size() == 2);
        subscription.dispose();

        assertThat(streamed).extracting(AccountOperation::getType)
                .containsExactly(OperationType.CREDIT, OperationType.DEBIT);
        assertThat(statement(id).getAccount().getBalance()).isEqualByComparingTo("1300");
        assertThat(statement(id).getOperations()).hasSize(2);
    }

    private AccountStatementDTO statement(String id) {
        CompletableFuture<AccountStatementDTO> response = queryController.getAccountStatement(id);
        return response.join();
    }
}
