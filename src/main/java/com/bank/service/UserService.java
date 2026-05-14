package com.bank.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.dto.UserDto;
import com.bank.entity.User;
import com.bank.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	private final UserRepository userRepository;
	private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

	@Transactional
	public User registerUser(UserDto userDto) {
		if (userDto == null) {
			throw new IllegalArgumentException("userDto is required");
		}
		if (userDto.getUsername() == null || userDto.getUsername().isBlank()) {
			throw new IllegalArgumentException("username is required");
		}
		if (userDto.getPassword() == null || userDto.getPassword().isBlank()) {
			throw new IllegalArgumentException("password is required");
		}
		if (userDto.getFirstname() == null || userDto.getFirstname().isBlank()) {
			throw new IllegalArgumentException("firstname is required");
		}
		if (userDto.getLastname() == null || userDto.getLastname().isBlank()) {
			throw new IllegalArgumentException("lastname is required");
		}

		User existing = userRepository.findByUsernameIgnoreCase(userDto.getUsername().trim());
		if (existing != null) {
			throw new IllegalArgumentException("username already exists");
		}

		// Public registration always creates standard customer users.
		List<String> roles = List.of("ROLE_USER");
		User.Gender gender = parseGender(userDto.getGender());

		User user = User.builder()
			.firstname(userDto.getFirstname().trim())
			.lastname(userDto.getLastname().trim())
			.username(userDto.getUsername().trim())
			.dob(userDto.getDob())
			.tel(userDto.getTel())
			.tag(userDto.getTag())
			.password(bCryptPasswordEncoder.encode(userDto.getPassword()))
			.gender(gender)
			.roles(roles)
			.build();

		return userRepository.save(user);
	}

	private static List<String> normalizeRoles(List<String> roles) {
		if (roles == null || roles.isEmpty()) {
			return List.of("ROLE_USER");
		}
		return roles.stream()
			.filter(r -> r != null && !r.isBlank())
			.map(String::trim)
			.map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
			.distinct()
			.toList();
	}

    public Map<String, Object> authenticateUser(UserDto userDto) {
		if (userDto == null || userDto.getUsername() == null || userDto.getUsername().isBlank()) {
			throw new IllegalArgumentException("username is required");
		}
		if (userDto.getPassword() == null || userDto.getPassword().isBlank()) {
			throw new IllegalArgumentException("password is required");
		}

		User user = userRepository.findByUsernameIgnoreCase(userDto.getUsername().trim());
		if (user == null) {
			throw new UsernameNotFoundException("User not found");
		}

		authenticationManager.authenticate(
			new UsernamePasswordAuthenticationToken(userDto.getUsername(), userDto.getPassword())
		);

		Map<String, Object> authObject = new HashMap<>();
		authObject.put("token", "Bearer " + jwtService.generateToken(user.getUsername()));
		authObject.put("user", user);
		return authObject;
    }

	private static User.Gender parseGender(String value) {
		if (value == null || value.isBlank()) {
			return User.Gender.OTHER;
		}
		try {
			return User.Gender.valueOf(value.trim().toUpperCase());
		} catch (RuntimeException ex) {
			throw new IllegalArgumentException("invalid gender");
		}
	}
}
