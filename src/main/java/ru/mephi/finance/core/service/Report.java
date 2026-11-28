package ru.mephi.finance.core.service;

import java.math.BigDecimal;
import java.util.List;
import ru.mephi.finance.core.model.Notification;

public record Report(
    BigDecimal income,
    BigDecimal expense,
    BigDecimal balance,
    List<CategoryTotal> incomeCategories,
    List<CategoryTotal> expenseCategories,
    List<BudgetStatus> budgets,
    List<Notification> notifications,
    boolean hasTransactions
) {

    public record CategoryTotal(String category, BigDecimal amount) {
    }

    public record BudgetStatus(String category, BigDecimal limit, BigDecimal spent, BigDecimal remaining) {

        public boolean overspent() {
            return remaining.signum() < 0;
        }
    }
}
