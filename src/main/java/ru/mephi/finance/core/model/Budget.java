package ru.mephi.finance.core.model;

import java.math.BigDecimal;
import ru.mephi.finance.core.exception.DomainException;

public record Budget(String category, BigDecimal limit) {

    public Budget {
        if (category == null || category.isBlank()) {
            throw new DomainException("категория бюджета не задана");
        }
        if (limit == null || limit.signum() <= 0) {
            throw new DomainException("лимит бюджета должен быть положительным числом");
        }
        category = category.trim();
        limit = Money.normalize(limit);
    }
}
