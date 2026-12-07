package com.example.ksb_requests.auth;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SessionService {

    private final SessionRepository repository;
    private final SessionTokenService tokenService;

    public SessionService(
            SessionRepository repository,
            SessionTokenService tokenService) {
        this.repository = repository;
        this.tokenService = tokenService;
    }

    // По токену находим пользователя действующей сессии
    public SessionUser requireUser(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Необходимо войти в систему");
        }

        String tokenHash = tokenService.hashToken(token);

        return repository.findUserBySession(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Сессия недействительна. Войдите заново"));
    }
}