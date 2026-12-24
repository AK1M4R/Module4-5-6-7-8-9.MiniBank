package com.minibank.service;

import com.minibank.Account;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private ClientService clientService;

    @Test
    void getClientAccounts_ShouldUseAccountRepositoryOnly() {
        // given
        Long clientId = 1L;
        when(accountRepository.findAll()).thenReturn(List.of(new Account(), new Account()));

        // when
        List<Account> accounts = clientService.getClientAccounts(clientId);

        // then
        assertEquals(2, accounts.size());
        
        // Проверяем, что вызов был именно к репозиторию
        verify(accountRepository, times(1)).findAll();
        
        // verifyNoMoreInteractions гарантирует, что не было скрытых вызовов (например, к AccountService, если бы цикл вернули)
        // В данном случае мы мокаем только репозитории, но смысл в том, чтобы проверить изоляцию.
        verifyNoMoreInteractions(accountRepository); 
    }
}
