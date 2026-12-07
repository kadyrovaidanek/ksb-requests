package com.example.ksb_requests.user;

// Данные пользователя
public record User(
                Integer id,
                String login,
                String password,
                String lastName,
                String firstName,
                String patronymic,
                String department,
                String role) {

        public String fullName() {
                return java.util.stream.Stream.of(lastName, firstName, patronymic)
                                .filter(part -> part != null && !part.isBlank())
                                .map(String::trim)
                                .collect(java.util.stream.Collectors.joining(" "));
        }

        // Данные для создания пользователя
        public record Create(
                        String login,
                        String password,
                        String lastName,
                        String firstName,
                        String patronymic,
                        String department) {
        }
}