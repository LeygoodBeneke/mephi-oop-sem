package ru.mephi.finance.core.validation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
import ru.mephi.finance.core.exception.DomainException;

public final class Validation {

    private static final Pattern LOGIN_PATTERN = Pattern.compile("[A-Za-z0-9_.-]{3,32}");
    private static final int MIN_PASSWORD_LENGTH = 6;

    private Validation() {
    }

    public static String login(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new DomainException("логин не может быть пустым");
        }
        String login = raw.trim();
        if (!LOGIN_PATTERN.matcher(login).matches()) {
            throw new DomainException(
                "логин должен содержать от 3 до 32 символов: буквы, цифры, '_', '-', '.'");
        }
        return login;
    }

    public static String password(String raw) {
        if (raw == null || raw.isEmpty()) {
            throw new DomainException("пароль не может быть пустым");
        }
        if (raw.length() < MIN_PASSWORD_LENGTH) {
            throw new DomainException("пароль должен содержать не менее " + MIN_PASSWORD_LENGTH + " символов");
        }
        return raw;
    }

    public static String categoryName(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new DomainException("имя категории не может быть пустым");
        }
        return raw.trim();
    }

    public static LocalDate date(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new DomainException("дата не может быть пустой");
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException exception) {
            throw new DomainException("дата должна быть в формате YYYY-MM-DD: " + raw);
        }
    }
}
