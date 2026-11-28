package com.minibank.service;

import com.minibank.Account;
import com.minibank.Client;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository; // Работаем напрямую с репо клиентов

    public AccountService(AccountRepository accountRepository, ClientRepository clientRepository) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
    }

    public Account openAccount(Long clientId, String accountNumber) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));
        return accountRepository.save(new Account(client, accountNumber, BigDecimal.ZERO));
    }

    public List<Account> getAccountsByClientId(Long clientId) {
        return accountRepository.findAll();
    }
}