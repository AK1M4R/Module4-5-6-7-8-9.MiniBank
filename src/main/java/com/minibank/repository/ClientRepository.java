package com.minibank.repository;

import com.minibank.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    
    // Derived-метод: Spring сам сгенерирует SQL для поиска по email
    Optional<Client> findByEmail(String email);

    // Derived-метод: Поиск клиентов, чей email начинается с определенного текста
    List<Client> findByEmailStartingWith(String prefix);

    // Переносим наш JOIN FETCH из модуля 6 в @Query (решаем проблему N+1)
    @Query("SELECT DISTINCT c FROM Client c LEFT JOIN FETCH c.accounts")
    List<Client> findAllWithAccounts();
}