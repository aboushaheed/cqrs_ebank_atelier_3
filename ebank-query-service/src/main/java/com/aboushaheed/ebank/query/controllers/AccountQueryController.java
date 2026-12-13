package com.aboushaheed.ebank.query.controllers;

import com.aboushaheed.ebank.query.dto.AccountDTO;
import com.aboushaheed.ebank.query.dto.AccountStatementDTO;
import com.aboushaheed.ebank.query.entities.AccountOperation;
import com.aboushaheed.ebank.query.queries.GetAccountStatementQuery;
import com.aboushaheed.ebank.query.queries.GetAllAccountsQuery;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryExecutionException;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/accounts")
@RequiredArgsConstructor
public class AccountQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/all")
    public CompletableFuture<List<AccountDTO>> getAllAccounts() {
        return queryGateway.query(new GetAllAccountsQuery(),
                ResponseTypes.multipleInstancesOf(AccountDTO.class));
    }

    @GetMapping("/accountStatement/{accountId}")
    public CompletableFuture<AccountStatementDTO> getAccountStatement(@PathVariable String accountId) {
        return queryGateway.query(new GetAccountStatementQuery(accountId),
                ResponseTypes.instanceOf(AccountStatementDTO.class));
    }

    @GetMapping(value = "/watch/{accountId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AccountOperation> watch(@PathVariable String accountId) {
        SubscriptionQueryResult<AccountStatementDTO, AccountOperation> result = queryGateway.subscriptionQuery(
                new GetAccountStatementQuery(accountId),
                ResponseTypes.instanceOf(AccountStatementDTO.class),
                ResponseTypes.instanceOf(AccountOperation.class));
        return result.initialResult()
                .thenMany(result.updates())
                .doFinally(signal -> result.cancel());
    }

    @ExceptionHandler(QueryExecutionException.class)
    public ProblemDetail handleFailedQuery(QueryExecutionException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }
}
