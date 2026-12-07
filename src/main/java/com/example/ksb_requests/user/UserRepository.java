package com.example.ksb_requests.user;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Работа с пользователями в БД
@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    // Подключение JdbcTemplate
    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Поиск пользователя по логину
    public Optional<User> findByLogin(String login) {
        List<User> users = jdbcTemplate.query(
                "SELECT * FROM public.find_user_by_login(?)",
                (resultSet, rowNumber) -> new User(
                        resultSet.getInt("id"),
                        resultSet.getString("login"),
                        resultSet.getString("password"),
                        resultSet.getString("last_name"),
                        resultSet.getString("first_name"),
                        resultSet.getString("patronymic"),
                        resultSet.getString("department"),
                        resultSet.getString("role")),
                login);
        if (users.size() > 1) {
            throw new IllegalStateException(
                    "Найдено несколько пользователей с одним логином");
        }
        if (users.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(users.get(0));
    }

}
