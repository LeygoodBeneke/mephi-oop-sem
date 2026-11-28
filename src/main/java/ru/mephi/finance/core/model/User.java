package ru.mephi.finance.core.model;

import ru.mephi.finance.core.exception.DomainException;

public record User(String login, String salt, String passwordHash) {

    public User {
        if (login == null || login.isBlank()) {
            throw new DomainException("логин не задан");
        }
        if (salt == null || salt.isBlank() || passwordHash == null || passwordHash.isBlank()) {
            throw new DomainException("учётные данные пользователя неполные");
        }
        login = login.trim();
    }
}
