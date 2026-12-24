package com.minibank.service;

import com.minibank.Account;
import com.minibank.Client;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClientService {
    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository; // Работаем напрямую с репо счетов

    public ClientService(ClientRepository clientRepository, AccountRepository accountRepository) {
        this.clientRepository = clientRepository;
        this.accountRepository = accountRepository;
    }

    public Client registerClient(String name, String email) {
        return clientRepository.save(new Client(name, email));
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new RuntimeException("Client not found"));
    }

    public List<Account> getClientAccounts(Long clientId) {
        return accountRepository.findAll(); // Упрощенно
    }
}