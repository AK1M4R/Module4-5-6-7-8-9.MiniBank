package com.minibank.service;

import com.minibank.Account;
import com.minibank.config.MiniBankProperties;
import com.minibank.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private MiniBankProperties properties;

    @InjectMocks
    private TransferService transferService;

    private Account fromAccount;
    private Account toAccount;

    @BeforeEach
    void setUp() {
        fromAccount = new Account();
        fromAccount.setBalance(new BigDecimal("1000.00"));
        
        toAccount = new Account();
        toAccount.setBalance(new BigDecimal("500.00"));

        // По умолчанию ставим порог крупного перевода 5000
        when(properties.getLargeTransferThreshold()).thenReturn(new BigDecimal("5000.00"));
    }

    @Test
    void transfer_ShouldSuccess_WhenEnoughFunds() {
        // given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(toAccount));

        // when
        transferService.transfer(1L, 2L, new BigDecimal("100.00"));

        // then
        assertEquals(new BigDecimal("900.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("600.00"), toAccount.getBalance());
        verify(accountRepository, times(2)).save(any(Account.class));
    }

    @Test
    void transfer_ShouldThrowException_WhenInsufficientFunds() {
        // given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(toAccount));

        // when & then
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> transferService.transfer(1L, 2L, new BigDecimal("2000.00")));
        
        assertTrue(exception.getMessage().contains("Insufficient funds") || exception.getMessage().contains("недостаточно"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void transfer_ShouldThrowException_WhenAccountNotFound() {
        // given
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        // when & then
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> transferService.transfer(1L, 2L, new BigDecimal("100.00")));
        
        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void transfer_ShouldTriggerLargeTransferLogic_WhenAmountExceedsThreshold() {
        // given
        when(accountRepository.findById(1L)).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(toAccount));
        // Настраиваем порог на 500, чтобы перевод на 600 его превысил
        when(properties.getLargeTransferThreshold()).thenReturn(new BigDecimal("500.00"));

        // when
        transferService.transfer(1L, 2L, new BigDecimal("600.00"));

        // then
        // Здесь мы могли бы проверить, что был вызван логгер или отправлено уведомление.
        // Но так как в коде просто System.out.println, тест просто пройдет без ошибок, 
        // подтверждая, что логика порога не ломает сам перевод.
        verify(properties, atLeastOnce()).getLargeTransferThreshold();
        assertEquals(new BigDecimal("400.00"), fromAccount.getBalance());
    }
}
