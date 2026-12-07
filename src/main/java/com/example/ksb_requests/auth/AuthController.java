package com.example.ksb_requests.auth;

import com.example.ksb_requests.user.User;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

// Авторизация пользователей
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionTokenService tokenService;
    private final SessionRepository sessionRepository;
    private final SessionService sessionService;

    // Подключение сервисов авторизации и сессий
    public AuthController(
            AuthService authService,
            SessionTokenService tokenService,
            SessionRepository sessionRepository, SessionService sessionService) {
        this.authService = authService;
        this.tokenService = tokenService;
        this.sessionRepository = sessionRepository;
        this.sessionService = sessionService;
    }

    // Текущий пользователь
    @GetMapping("/me")
    public SessionUser me(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Необходимо войти в систему");
        }
        return sessionService.requireUser(authorization.substring(7));
    }

    // Вход в систему
    @PostMapping("/login")
    public LoginResponse login(
            @RequestParam("login") String login,
            @RequestParam("password") String password) {

        User user = authService.authenticate(login, password)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Неверный логин или пароль"));

        String token = tokenService.generateToken();
        String tokenHash = tokenService.hashToken(token);

        sessionRepository.createSession(
                tokenHash,
                user.id(),
                null);

        return new LoginResponse(token, user.role());
    }

    // Данные ответа при входе
    public record LoginResponse(
            String token, String role) {
    }
}
