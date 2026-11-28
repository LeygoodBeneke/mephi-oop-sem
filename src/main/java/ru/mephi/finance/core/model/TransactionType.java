package ru.mephi.finance.core.model;

import ru.mephi.finance.core.exception.DomainException;

public enum TransactionType {

    INCOME("доход"),
    EXPENSE("расход");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static TransactionType fromLabel(String value) {
        return switch (value.toLowerCase()) {
            case "income", "доход" -> INCOME;
            case "expense", "расход" -> EXPENSE;
            default -> throw new DomainException("тип категории должен быть income или expense: " + value);
        };
    }
}
