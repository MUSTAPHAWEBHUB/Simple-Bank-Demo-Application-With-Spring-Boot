package com.bank.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class RandomUtil {
	private final SecureRandom secureRandom = new SecureRandom();

	public String generateNumericString(int length) {
		StringBuilder sb = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			int digit = secureRandom.nextInt(10);
			sb.append(digit);
		}
		return sb.toString();
	}
}
