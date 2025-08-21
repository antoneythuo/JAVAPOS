package com.smartpos.users;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public List<UserDto> list() {
		return userService.listUsers().stream().map(UserDto::from).toList();
	}

	public record UserDto(Long id, String username, Role role, boolean enabled) {
		public static UserDto from(User user) {
			return new UserDto(user.getId(), user.getUsername(), user.getRole(), user.isEnabled());
		}
	}
} 