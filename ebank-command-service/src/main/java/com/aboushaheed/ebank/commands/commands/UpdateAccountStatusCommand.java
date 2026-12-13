package com.aboushaheed.ebank.commands.commands;

import com.aboushaheed.ebank.commons.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class UpdateAccountStatusCommand {
    @TargetAggregateIdentifier
    private final String accountId;
    private final AccountStatus status;
}
