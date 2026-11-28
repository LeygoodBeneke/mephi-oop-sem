package ru.mephi.finance.core.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import ru.mephi.finance.core.exception.DomainException;

public record Transaction(
    UUID id,
    TransactionType type,
    String category,
    BigDecimal amount,
    Instant timestamp,
    String note
) {

    public Transaction {
        if (id == null) {
            throw new DomainException("операция должна иметь идентификатор");
        }
        if (type == null) {
            throw new DomainException("тип операции не задан");
        }
        if (category == null || category.isBlank()) {
            throw new DomainException("категория операции не может быть пустой");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new DomainException("сумма операции должна быть положительной");
        }
        if (timestamp == null) {
            throw new DomainException("время операции не задано");
        }
        category = category.trim();
        amount = Money.normalize(amount);
        note = note == null ? "" : note;
    }

    public static Transaction create(
        TransactionType type,
        String category,
        BigDecimal amount,
        Instant timestamp,
        String note
    ) {
        return new Transaction(UUID.randomUUID(), type, category, amount, timestamp, note);
    }

    public Transaction withCategory(String newCategory) {
        return new Transaction(id, type, newCategory, amount, timestamp, note);
    }
}
