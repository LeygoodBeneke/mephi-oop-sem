package ru.mephi.finance.core.model;

import ru.mephi.finance.core.exception.DomainException;

public record Notification(NotificationLevel level, String message) {

    public Notification {
        if (level == null || message == null || message.isBlank()) {
            throw new DomainException("уведомление должно иметь уровень и текст");
        }
    }

    public static Notification info(String message) {
        return new Notification(NotificationLevel.INFO, message);
    }

    public static Notification warning(String message) {
        return new Notification(NotificationLevel.WARNING, message);
    }
}
