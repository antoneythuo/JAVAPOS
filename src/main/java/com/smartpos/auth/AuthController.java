package com.smartpos.auth;

import com.smartpos.security.JwtService;
import com.smartpos.users.Role;
import com.smartpos.users.User;
import com.smartpos.users.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final UserService userService;

	public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UserService userService) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.userService = userService;
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
			new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
		);
		UserDetails principal = (UserDetails) authentication.getPrincipal();
		String token = jwtService.generateToken(principal);
		return ResponseEntity.ok(new AuthResponse(token));
	}

	@PostMapping("/register")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest request) {
		User user = userService.createUser(request.getUsername(), request.getPassword(), request.getRole(), true);
		return ResponseEntity.ok(UserDto.from(user));
	}

	@Data
	public static class LoginRequest {
		@NotBlank
		private String username;
		@NotBlank
		private String password;
	}

	@Data
	public static class RegisterRequest {
		@NotBlank
		private String username;
		@NotBlank
		private String password;
		private Role role;
	}

	@Data
	public static class AuthResponse {
		private final String token;
	}

	@Data
	public static class UserDto {
		private Long id;
		private String username;
		private Role role;
		private boolean enabled;

		public static UserDto from(User user) {
			UserDto dto = new UserDto();
			dto.id = user.getId();
			dto.username = user.getUsername();
			dto.role = user.getRole();
			dto.enabled = user.isEnabled();
			return dto;
		}
	}
} 