package com.bank.controller;

import com.bank.dto.UserDto;
import com.bank.entity.User;
import com.bank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;


    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody UserDto userDto) {
		User user = userService.registerUser(userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(user));
    }

    @PostMapping("/auth")
    public ResponseEntity<AuthResponse> authenticateUser(@RequestBody UserDto userDto) {
        var authObject = userService.authenticateUser(userDto);
        String token = (String) authObject.get("token");
        UserResponse user = UserResponse.from((User) authObject.get("user"));
        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, token)
                .body(new AuthResponse(token, user));
    }

    public record AuthResponse(
        String token,
        UserResponse user
    ) {}

	public record UserResponse(
		UUID uid,
		String firstname,
		String lastname,
		String username,
		LocalDate dob,
		String tel,
		String tag,
		User.Gender gender,
		List<String> roles
	) {
		static UserResponse from(User user) {
			if (user == null) {
				return null;
			}
			return new UserResponse(
				user.getUid(),
				user.getFirstname(),
				user.getLastname(),
				user.getUsername(),
				user.getDob(),
				user.getTel(),
				user.getTag(),
				user.getGender(),
				user.getRoles()
			);
		}
	}
}
