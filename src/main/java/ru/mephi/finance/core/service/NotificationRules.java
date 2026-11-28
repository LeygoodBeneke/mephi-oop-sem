package ru.mephi.finance.core.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.model.Transaction;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.core.model.Wallet;

public final class NotificationRules {

    private static final BigDecimal NEAR_LIMIT_PERCENT = BigDecimal.valueOf(80);

    private NotificationRules() {
    }

    public static List<Notification> afterOperation(Wallet wallet, Transaction transaction) {
        List<Notification> notifications = new ArrayList<>();
        if (transaction.type() != TransactionType.EXPENSE) {
            return notifications;
        }
        budgetNotices(wallet, transaction.category(), notifications);
        BigDecimal amount = transaction.amount();
        BigDecimal income = wallet.total(TransactionType.INCOME, null, Set.of());
        BigDecimal expense = wallet.total(TransactionType.EXPENSE, null, Set.of());
        BigDecimal previousExpense = expense.subtract(amount);
        if (expense.compareTo(income) > 0 && previousExpense.compareTo(income) <= 0) {
            notifications.add(Notification.warning(
                "расходы превышают доходы на " + Money.format(expense.subtract(income))));
        }
        BigDecimal balance = income.subtract(expense);
        BigDecimal previousBalance = balance.add(amount);
        if (balance.signum() < 0 && previousBalance.signum() >= 0) {
            notifications.add(Notification.warning("баланс отрицательный: " + Money.format(balance)));
        } else if (balance.signum() == 0 && previousBalance.signum() != 0) {
            notifications.add(Notification.info("баланс равен нулю"));
        }
        return notifications;
    }

    private static void budgetNotices(Wallet wallet, String category, List<Notification> notifications) {
        wallet.budget(category).ifPresent(budget -> {
            BigDecimal spent = wallet.spent(budget.category());
            BigDecimal limit = budget.limit();
            if (spent.compareTo(limit) > 0) {
                notifications.add(Notification.warning("бюджет «" + budget.category() + "» превышен на "
                    + Money.format(spent.subtract(limit))));
                return;
            }
            boolean nearLimit = spent.multiply(BigDecimal.valueOf(100))
                .compareTo(limit.multiply(NEAR_LIMIT_PERCENT)) >= 0;
            if (nearLimit) {
                notifications.add(Notification.info("израсходовано " + Money.percent(spent, limit)
                    + "% бюджета «" + budget.category() + "», осталось "
                    + Money.format(limit.subtract(spent))));
            }
        });
    }
}
