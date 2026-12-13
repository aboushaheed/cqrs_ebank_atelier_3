package com.aboushaheed.ebank.commons.events;

import com.aboushaheed.ebank.commons.enums.AccountStatus;

public record AccountStatusUpdatedEvent(String accountId, AccountStatus previousStatus, AccountStatus newStatus) {
}
