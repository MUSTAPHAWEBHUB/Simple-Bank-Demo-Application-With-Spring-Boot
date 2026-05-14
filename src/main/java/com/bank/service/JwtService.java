package com.bank.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;

	@Value("${jwt.expiration-ms:86400000}")
	private long expirationMs;

	public SecretKey getSecretKey() {
		return Keys.hmacShaKeyFor(sha256(secret));
	}

    public String generateToken(String username) {
		Date now = new Date();
		Date expiration = new Date(now.getTime() + expirationMs);

		return Jwts.builder()
			.subject(username)
			.issuedAt(now)
			.expiration(expiration)
			.signWith(getSecretKey(), Jwts.SIG.HS256)
			.compact();
    }

    public Claims extractClaims(String token) {
		String normalized = normalizeToken(token);
		return Jwts.parser()
			.verifyWith(getSecretKey())
			.build()
			.parseSignedClaims(normalized)
			.getPayload();
    }

    public String extractClaim(String token) {
		return extractClaims(token).getSubject();
    }

    public Boolean isTokenValid(String token) {
		try {
			Date expiration = extractExpiration(token);
			return expiration != null && expiration.after(new Date());
		} catch (RuntimeException ex) {
			return false;
		}
    }

    public Date extractExpiration(String token) {
		return extractClaims(token).getExpiration();
    }

	private static String normalizeToken(String token) {
		if (token == null) {
			return null;
		}
		String trimmed = token.trim();
		if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
			return trimmed.substring(7).trim();
		}
		return trimmed;
	}

	private static byte[] sha256(String value) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			return digest.digest((value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 not available", ex);
		}
	}
}
