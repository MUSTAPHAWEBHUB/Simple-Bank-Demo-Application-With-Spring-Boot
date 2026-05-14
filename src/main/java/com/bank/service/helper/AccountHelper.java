package com.bank.service.helper;

import com.bank.dto.AccountDto;
import com.bank.entity.Account;
import com.bank.entity.User;
import com.bank.repository.AccountRepository;
import com.bank.util.RandomUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountHelper {

    private final AccountRepository accountRepository;
	private final RandomUtil randomUtil;

    private static final Map<String, String> CURRENCIES = Map.of(
        "MAD", "Moroccan Dirham",
        "USD", "US Dollar",
        "EUR", "Euro"
    );

    @Transactional
    public Account createAccount(AccountDto accountDto, User user) {
		if (accountDto == null) {
			throw new IllegalArgumentException("accountDto is required");
		}
		if (user == null || user.getUid() == null) {
			throw new IllegalArgumentException("user is required");
		}
		if (accountDto.getCode() == null || accountDto.getCode().isBlank()) {
			throw new IllegalArgumentException("code is required");
		}
		String code = accountDto.getCode().trim().toUpperCase();
		if (!CURRENCIES.containsKey(code)) {
			throw new IllegalArgumentException("unsupported currency code: " + code);
		}

		validateAccountNonExistsForUser(code, user.getUid());

		String accountNumber;
        do {
            accountNumber = randomUtil.generateNumericString(10);
        } while (accountRepository.existsByAccountNumber(accountNumber));

		String label = accountDto.getLabel() == null || accountDto.getLabel().isBlank()
			? CURRENCIES.get(code)
			: accountDto.getLabel().trim();

        Account account = Account.builder()
			.accountNumber(accountNumber)
			.balance(BigDecimal.ZERO)
			.accountName(label)
			.owner(user)
			.currency(code)
			.code(code)
			.symbol(accountDto.getSymbol() != 0 ? accountDto.getSymbol() : '$')
			.label(label)
			.status(Account.Status.ACTIVE)
			.type(Account.Type.CURRENT)
			.build();

        return accountRepository.save(account);
    }

    public void validateAccountNonExistsForUser(String code, UUID uid) {
        if (accountRepository.existsByCodeAndOwnerUid(code, uid)) {
            throw new IllegalArgumentException("Account with currency " + code + " already exists for this user");
        }
    }
}
