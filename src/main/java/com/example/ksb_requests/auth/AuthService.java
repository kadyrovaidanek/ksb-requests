package com.example.ksb_requests.auth;

import java.util.Optional;
import com.example.ksb_requests.user.User;
import com.example.ksb_requests.user.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Optional<User> authenticate(String login, String rawPassword) {
        if (login == null || login.isBlank()
                || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> foundUser = userRepository.findByLogin(login);

        if (foundUser.isEmpty()) {
            return Optional.empty();
        }

        User user = foundUser.get();
        boolean passwordMatches = passwordEncoder.matches(rawPassword, user.password());
        if (!passwordMatches) {
            return Optional.empty();
        }
        return Optional.of(user);
    }
}
