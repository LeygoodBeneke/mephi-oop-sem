package ru.mephi.finance.core.model;

import ru.mephi.finance.core.exception.DomainException;

public record Category(String name, TransactionType type) {

    public Category {
        if (name == null || name.isBlank()) {
            throw new DomainException("имя категории не может быть пустым");
        }
        if (type == null) {
            throw new DomainException("тип категории не задан");
        }
        name = name.trim();
    }
}
