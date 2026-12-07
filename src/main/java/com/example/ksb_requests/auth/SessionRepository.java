package com.example.ksb_requests.auth;

import java.time.OffsetDateTime;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class SessionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SessionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createSession(
            String tokenHash,
            Integer userId,
            OffsetDateTime expiresAt) {

        jdbcTemplate.queryForObject(
                "SELECT public.create_session(?, ?, ?)",
                (resultSet, rowNumber) -> Boolean.TRUE,
                tokenHash,
                userId,
                expiresAt);
    }

    public Optional<SessionUser> findUserBySession(String tokenHash) {
        return jdbcTemplate.query(
                "SELECT * FROM public.find_user_by_session(?)",
                (rs, rowNum) -> new SessionUser(
                        rs.getObject("id", Integer.class),
                        rs.getString("login"),
                        rs.getString("full_name"),
                        rs.getString("department"),
                        rs.getString("role")),
                tokenHash).stream().findFirst();
    }
}