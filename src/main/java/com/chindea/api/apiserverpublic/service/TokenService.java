package com.chindea.api.apiserverpublic.service;

import com.chindea.api.apiserverpublic.domain.Token;
import com.chindea.api.apiserverpublic.repository.TokenRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class TokenService {

    private final TokenRepository tokenRepository;

    public TokenService(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    public ResponseEntity<Optional<Token>> findByUUID(String uuid) {
        return ResponseEntity.ok(tokenRepository.findByUUID(uuid));
    }

    public void save(Token token) {
        tokenRepository.save(token);
    }

    // Demo: return a dummy JSON payload mimicking a Hypixel API response
    public String fetchDataFromHypixelApi(String uuid) {
        return "{" +
                "\"status\":\"ok\"," +
                "\"source\":\"demo\"," +
                "\"uuid\":\"" + uuid + "\"," +
                "\"profiles\":[{\"profile_id\":\"demo-profile\",\"collections\":{\"Mining\":{\"Cobblestone\":123}}}]" +
                "}";
    }

    // Helper to create a demo token entity
    public Token createOrUpdateTokenForUuid(String uuid) {
        Optional<Token> existing = tokenRepository.findByUUID(uuid);
        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(86400);
        Token t = existing.orElseGet(Token::new);
        t.setUUID(uuid);
        t.setToken("mock-token-" + UUID.randomUUID());
        t.setExpiration(expiration);
        return tokenRepository.save(t);
    }
}
