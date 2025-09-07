package com.jpmc.midascore.controller;

import com.jpmc.midascore.foundation.Balance;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController {
	private final UserRepository userRepository;

	public BalanceController(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping("/balance")
	public ResponseEntity<Balance> getBalance(@RequestParam("userId") Long userId) {
		try {
			UserRecord user = userRepository.findById(userId).orElse(null);
			if (user == null) {
				return ResponseEntity.ok(new Balance(0f));
			}
			return ResponseEntity.ok(new Balance(user.getBalance()));
		} catch (Exception e) {
			return ResponseEntity.ok(new Balance(0f));
		}
	}
}
