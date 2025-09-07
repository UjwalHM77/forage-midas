package com.jpmc.midascore.service;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.integration.Incentive;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
public class TransactionService {
	private final UserRepository userRepository;
	private final TransactionRecordRepository transactionRecordRepository;
	private final RestTemplate restTemplate = new RestTemplate();

	public TransactionService(UserRepository userRepository, TransactionRecordRepository transactionRecordRepository) {
		this.userRepository = userRepository;
		this.transactionRecordRepository = transactionRecordRepository;
	}

	@Transactional
	public void process(Transaction incoming) {
		UserRecord sender = userRepository.findById(incoming.getSenderId()).orElse(null);
		UserRecord recipient = userRepository.findById(incoming.getRecipientId()).orElse(null);
		if (sender == null || recipient == null) {
			return; // invalid ids
		}
		float amount = incoming.getAmount();
		if (sender.getBalance() < amount) {
			return; // insufficient funds
		}
		// get incentive from external API
		Incentive incentive = restTemplate.postForObject("http://localhost:8080/incentive", incoming, Incentive.class);
		float incentiveAmount = incentive != null ? incentive.getAmount() : 0f;

		// apply balances
		sender.setBalance(sender.getBalance() - amount);
		recipient.setBalance(recipient.getBalance() + amount + incentiveAmount);
		userRepository.save(sender);
		userRepository.save(recipient);
		// persist transaction record
		TransactionRecord record = new TransactionRecord(sender, recipient, amount, incentiveAmount);
		transactionRecordRepository.save(record);
	}
}
