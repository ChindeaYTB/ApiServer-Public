package com.chindea.api.apiserverpublic.repository;

import com.chindea.api.apiserverpublic.domain.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByUUID(String UUID);
}
