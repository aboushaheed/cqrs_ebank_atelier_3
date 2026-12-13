package com.aboushaheed.ebank.commons.events;

import com.aboushaheed.ebank.commons.enums.AccountStatus;

public record AccountActivatedEvent(String accountId, AccountStatus status) {
}
