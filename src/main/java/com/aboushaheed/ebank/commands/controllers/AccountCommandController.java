package com.aboushaheed.ebank.commands.controllers;

import com.aboushaheed.ebank.commands.commands.AddAccountCommand;
import com.aboushaheed.ebank.commands.commands.CreditAccountCommand;
import com.aboushaheed.ebank.commands.commands.DebitAccountCommand;
import com.aboushaheed.ebank.commands.commands.UpdateAccountStatusCommand;
import com.aboushaheed.ebank.commands.dto.AddAccountRequestDTO;
import com.aboushaheed.ebank.commands.dto.CreditAccountRequestDTO;
import com.aboushaheed.ebank.commands.dto.DebitAccountRequestDTO;
import com.aboushaheed.ebank.commands.dto.UpdateAccountStatusRequestDTO;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DomainEventMessage;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/accounts")
@RequiredArgsConstructor
public class AccountCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/add")
    public CompletableFuture<String> addAccount(@RequestBody AddAccountRequestDTO request) {
        return commandGateway.send(new AddAccountCommand(
                UUID.randomUUID().toString(),
                request.initialBalance(),
                request.currency()));
    }

    @PostMapping("/credit")
    public CompletableFuture<Void> creditAccount(@RequestBody CreditAccountRequestDTO request) {
        return commandGateway.send(new CreditAccountCommand(
                request.accountId(),
                request.amount(),
                request.currency()));
    }

    @PostMapping("/debit")
    public CompletableFuture<Void> debitAccount(@RequestBody DebitAccountRequestDTO request) {
        return commandGateway.send(new DebitAccountCommand(
                request.accountId(),
                request.amount(),
                request.currency()));
    }

    @PutMapping("/updateStatus")
    public CompletableFuture<Void> updateStatus(@RequestBody UpdateAccountStatusRequestDTO request) {
        return commandGateway.send(new UpdateAccountStatusCommand(
                request.accountId(),
                request.status()));
    }

    @GetMapping("/eventStore/{accountId}")
    public List<? extends DomainEventMessage<?>> eventStore(@PathVariable String accountId) {
        return eventStore.readEvents(accountId).asStream().toList();
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class,
            AggregateNotFoundException.class,
            CommandExecutionException.class
    })
    public ProblemDetail handleRejectedCommand(Exception exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
}
