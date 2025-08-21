package com.smartpos.users;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public User createUser(String username, String rawPassword, Role role, boolean enabled) {
		if (userRepository.existsByUsername(username)) {
			throw new IllegalArgumentException("Username already exists");
		}
		User user = User.builder()
			.username(username)
			.password(passwordEncoder.encode(rawPassword))
			.role(role)
			.enabled(enabled)
			.build();
		return userRepository.save(user);
	}

	public List<User> listUsers() {
		return userRepository.findAll();
	}
} 