package com.example.ksb_requests.user;

import java.util.Optional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Проверка наличия пользователя
@RestController
public class UserCheckController {
    private final UserRepository userRepository;

    // Подключение репозитория пользователей
    public UserCheckController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Проверка пользователя по логину
    @GetMapping("/dev/user-check")
    public String checkUser(@RequestParam("login") String login) {
        Optional<User> user = userRepository.findByLogin(login);
        if (user.isEmpty()) {
            return "Пользователь не найден";
        }
        return "Пользователь найден:" + user.get().login();
    }

}
