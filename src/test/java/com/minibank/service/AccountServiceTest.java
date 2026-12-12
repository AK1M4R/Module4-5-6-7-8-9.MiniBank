package com.minibank.service;

import com.minibank.Account;
import com.minibank.Client;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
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
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void openAccount_ShouldThrowException_WhenClientNotFound() {
        // given
        Long nonExistentClientId = 99L;
        when(clientRepository.findById(nonExistentClientId)).thenReturn(Optional.empty());

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> accountService.openAccount(nonExistentClientId, "ACC-123"));
        
        assertEquals("Client not found", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class)); // Проверяем, что счет не создавался
    }

    @Test
    void openAccount_ShouldCreateAccount_WhenClientExists() {
        // given
        Long clientId = 1L;
        Client client = new Client("Test", "test@test.com");
        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client));
        
        Account savedAccount = new Account(client, "ACC-123", BigDecimal.ZERO);
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // when
        Account result = accountService.openAccount(clientId, "ACC-123");

        // then
        assertNotNull(result);
        assertEquals("ACC-123", result.getAccountNumber());
        assertEquals(BigDecimal.ZERO, result.getBalance());
        verify(accountRepository, times(1)).save(any(Account.class));
    }
}
