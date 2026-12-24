package com.minibank;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest(properties = {
	    "spring.liquibase.enabled=false",
		"minibank.large-transfer-threshold=5000.00"
	})
@AutoConfigureMockMvc
class TransferIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ClientRepository clientRepository; // Добавили репозиторий клиентов

    @Autowired
    private ObjectMapper objectMapper;

    private Long fromId;
    private Long toId;

    @BeforeEach
    void setUp() {
        // Очищаем в правильном порядке: сначала счета, потом клиентов
        accountRepository.deleteAll();
        clientRepository.deleteAll();

        // 1. Создаем клиента (без него счет не сохранится)
        Client client = new Client("Test User", "test@integration.com");
        client = clientRepository.save(client);

        // 2. Создаем счет отправителя
        Account from = new Account();
        from.setBalance(new BigDecimal("1000.00"));
        from.setAccountNumber("ACC-FROM");
        from.setClient(client); // Привязываем к клиенту
        fromId = accountRepository.save(from).getId();

        // 3. Создаем счет получателя
        Account to = new Account();
        to.setBalance(new BigDecimal("0.00"));
        to.setAccountNumber("ACC-TO");
        to.setClient(client); // Привязываем к клиенту
        toId = accountRepository.save(to).getId();
    }

    @Test
    void transfer_ShouldUpdateBalances_WhenRequestIsValid() throws Exception {
        // given
        Map<String, Object> request = Map.of(
                "fromAccountId", fromId,
                "toAccountId", toId,
                "amount", "200.00"
        );

        // when & then
        mockMvc.perform(post("/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Transfer successful"));

        // Проверяем реальное изменение баланса в БД (H2)
        Account updatedFrom = accountRepository.findById(fromId).orElseThrow();
        Account updatedTo = accountRepository.findById(toId).orElseThrow();

        assertEquals(0, new BigDecimal("800.00").compareTo(updatedFrom.getBalance()));
        assertEquals(0, new BigDecimal("200.00").compareTo(updatedTo.getBalance()));
    }

    @Test
    void transfer_ShouldReturnError_WhenInsufficientFunds() throws Exception {
        // given
        Map<String, Object> request = Map.of(
                "fromAccountId", fromId,
                "toAccountId", toId,
                "amount", "5000.00" // Больше, чем есть
        );

        // when & then
        mockMvc.perform(post("/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()); // Наш контроллер возвращает 400

        // ПРОВЕРКА @Transactional (откат изменений)
        // Баланс отправителя должен остаться прежним (1000.00), а не уменьшиться!
        Account unchangedFrom = accountRepository.findById(fromId).orElseThrow();
        assertEquals(0, new BigDecimal("1000.00").compareTo(unchangedFrom.getBalance()));
    }
    
    @Test
    void transfer_ShouldReturnError_WhenAccountNotFound() throws Exception {
        // given
        Map<String, Object> request = Map.of(
                "fromAccountId", fromId,
                "toAccountId", 9999L, // Несуществующий ID
                "amount", "100.00"
        );

        // when & then
        mockMvc.perform(post("/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}