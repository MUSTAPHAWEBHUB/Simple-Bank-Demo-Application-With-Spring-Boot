package com.bank.repository;

import com.bank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;


public interface AccountRepository extends JpaRepository<Account, UUID> {
	boolean existsByAccountNumber(String accountNumber);

    Optional<Account> findByAccountNumber(String accountNumber);

	boolean existsByCodeAndOwnerUid(String code, UUID uid);

	List<Account> findAllByOwnerUid(UUID uid);
}
