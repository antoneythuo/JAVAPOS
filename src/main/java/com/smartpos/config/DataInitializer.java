package com.smartpos.config;

import com.smartpos.users.Role;
import com.smartpos.users.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	@Bean
	CommandLineRunner seedUsers(UserService userService) {
		return args -> {
			try {
				userService.createUser("admin", "admin123", Role.ADMIN, true);
				log.info("Seeded default admin user (admin/admin123)");
			} catch (IllegalArgumentException ignored) {}
			try {
				userService.createUser("cashier", "cashier123", Role.CASHIER, true);
				log.info("Seeded default cashier user (cashier/cashier123)");
			} catch (IllegalArgumentException ignored) {}
		};
	}
} 