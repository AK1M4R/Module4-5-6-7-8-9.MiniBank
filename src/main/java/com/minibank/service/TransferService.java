package com.minibank.service;

import com.minibank.Account;
import com.minibank.config.MiniBankProperties;
import com.minibank.kafka.TransactionEvent;
import com.minibank.kafka.TransactionEventProducer;
import com.minibank.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final MiniBankProperties properties;
    private final TransactionEventProducer eventProducer;

    // Constructor Injection
    public TransferService(AccountRepository accountRepository,
                           MiniBankProperties properties,
                           TransactionEventProducer eventProducer) {
        this.accountRepository = accountRepository;
        this.properties = properties;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        BigDecimal threshold = properties.getLargeTransferThreshold();
        if (threshold != null && amount.compareTo(threshold) > 0) {
            System.out.println("!!! ВНИМАНИЕ: Крупный перевод на сумму " + amount + " (порог: " + threshold + ")");
        }

        Account from = accountRepository.findById(fromId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        Account to = accountRepository.findById(toId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (from.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        accountRepository.save(from);
        accountRepository.save(to);

        // Публикуем событие только после успешного перевода
        String eventId = UUID.randomUUID().toString();
        TransactionEvent event = new TransactionEvent(
                eventId,
                fromId,
                toId,
                amount.toPlainString(),
                "SUCCESS"
        );
        eventProducer.send(event);
        //eventProducer.send(event); // второй раз
    }
}