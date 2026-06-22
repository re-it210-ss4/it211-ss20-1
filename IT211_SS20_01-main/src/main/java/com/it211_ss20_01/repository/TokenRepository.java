package com.it211_ss20_01.repository;

import com.it211_ss20_01.entity.Employee;
import com.it211_ss20_01.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenRepository
        extends JpaRepository<Token, Long> {

    Optional<Token> findByToken(String token);

    List<Token> findByEmployee(Employee employee);
}