package com.aboushaheed.ebank.query.repositories;

import com.aboushaheed.ebank.query.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
