package ru.mephi.finance.infrastructure.persistence.dto;

import java.util.List;

public record WalletFileDto(
    int formatVersion,
    String owner,
    List<CategoryDto> categories,
    List<TransactionDto> transactions,
    List<BudgetDto> budgets
) {

    public static final int CURRENT_VERSION = 1;

    public record CategoryDto(String name, String type) {
    }

    public record TransactionDto(
        String id,
        String type,
        String category,
        String amount,
        String timestamp,
        String note
    ) {
    }

    public record BudgetDto(String category, String amount) {
    }
}
