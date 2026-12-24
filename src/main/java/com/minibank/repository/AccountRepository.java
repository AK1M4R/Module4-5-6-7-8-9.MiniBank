package com.minibank.repository;

import com.minibank.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {
    
    // Derived-метод: Получить все счета конкретного клиента
    List<Account> findByClientId(Long clientId);
    
    // Derived-метод: Найти счет по его номеру
    Account findByAccountNumber(String accountNumber);
}