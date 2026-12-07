package com.example.ksb_requests.auth;

public record SessionUser(
        Integer id,
        String login,
        String fullName,
        String department,
        String role) {
}