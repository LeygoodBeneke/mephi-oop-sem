package ru.mephi.finance.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.model.NotificationLevel;
import ru.mephi.finance.core.model.Transaction;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.support.Fixtures;

class NotificationRulesTest {

    @Test
    void warnsAtEightyPercentOfBudget() {
        Wallet wallet = new Wallet("alice");
        wallet.addCategory("Еда", TransactionType.EXPENSE);
        wallet.setBudget("Еда", new BigDecimal("4000"));
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("3000"), Fixtures.NOW, "");
        Transaction last = wallet.addTransaction(
            TransactionType.EXPENSE, "Еда", new BigDecimal("300"), Fixtures.NOW, "");

        List<Notification> notifications = NotificationRules.afterOperation(wallet, last);

        assertTrue(messages(notifications).stream().anyMatch(message -> message.contains("82,5%")));
    }

    @Test
    void warnsWhenBudgetExceeded() {
        Wallet wallet = new Wallet("alice");
        wallet.addCategory("Развлечения", TransactionType.EXPENSE);
        wallet.setBudget("Развлечения", new BigDecimal("3000"));
        wallet.addTransaction(TransactionType.EXPENSE, "Развлечения", new BigDecimal("3000"), Fixtures.NOW, "");
        Transaction last = wallet.addTransaction(
            TransactionType.EXPENSE, "Развлечения", new BigDecimal("500"), Fixtures.NOW, "");

        List<Notification> notifications = NotificationRules.afterOperation(wallet, last);

        assertTrue(messages(notifications).stream()
            .anyMatch(message -> message.contains("превышен на 500,00")));
        assertEquals(NotificationLevel.WARNING, notifications.get(0).level());
    }

    @Test
    void warnsWhenExpensesExceedIncome() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.INCOME, "Зарплата", new BigDecimal("1000"), Fixtures.NOW, "");
        Transaction last = wallet.addTransaction(
            TransactionType.EXPENSE, "Еда", new BigDecimal("1500"), Fixtures.NOW, "");

        List<Notification> notifications = NotificationRules.afterOperation(wallet, last);

        assertTrue(messages(notifications).stream()
            .anyMatch(message -> message.contains("расходы превышают доходы на 500,00")));
        assertTrue(messages(notifications).stream()
            .anyMatch(message -> message.contains("баланс отрицательный")));
    }

    @Test
    void doesNotRepeatCrossingNotification() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.INCOME, "Зарплата", new BigDecimal("1000"), Fixtures.NOW, "");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("1500"), Fixtures.NOW, "");
        Transaction last = wallet.addTransaction(
            TransactionType.EXPENSE, "Еда", new BigDecimal("100"), Fixtures.NOW, "");

        List<Notification> notifications = NotificationRules.afterOperation(wallet, last);

        assertEquals(List.of(), messages(notifications));
    }

    @Test
    void informsAboutZeroBalance() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.INCOME, "Зарплата", new BigDecimal("1000"), Fixtures.NOW, "");
        Transaction last = wallet.addTransaction(
            TransactionType.EXPENSE, "Еда", new BigDecimal("1000"), Fixtures.NOW, "");

        List<Notification> notifications = NotificationRules.afterOperation(wallet, last);

        assertTrue(messages(notifications).contains("баланс равен нулю"));
    }

    @Test
    void incomeProducesNoNotifications() {
        Wallet wallet = new Wallet("alice");
        Transaction last = wallet.addTransaction(
            TransactionType.INCOME, "Зарплата", new BigDecimal("1000"), Fixtures.NOW, "");

        assertEquals(List.of(), NotificationRules.afterOperation(wallet, last));
    }

    @Test
    void warnsOnEveryExpenseWhileBudgetIsExceeded() {
        Wallet wallet = new Wallet("alice");
        wallet.addCategory("Еда", TransactionType.EXPENSE);
        wallet.setBudget("Еда", new BigDecimal("100"));
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("300"), Fixtures.NOW, "");
        Transaction last = wallet.addTransaction(
            TransactionType.EXPENSE, "Еда", new BigDecimal("100"), Fixtures.NOW, "");

        List<Notification> notifications = NotificationRules.afterOperation(wallet, last);

        assertTrue(messages(notifications).stream()
            .anyMatch(message -> message.contains("превышен на 300,00")));
    }

    @Test
    void doesNotWarnBeforeThreshold() {
        Wallet wallet = new Wallet("alice");
        wallet.addCategory("Еда", TransactionType.EXPENSE);
        wallet.setBudget("Еда", new BigDecimal("4000"));
        Transaction last = wallet.addTransaction(
            TransactionType.EXPENSE, "Еда", new BigDecimal("300"), Fixtures.NOW, "");
        wallet.addTransaction(TransactionType.INCOME, "Зарплата", new BigDecimal("1000"), Fixtures.NOW, "");

        List<Notification> notifications = NotificationRules.afterOperation(wallet, last);

        assertTrue(messages(notifications).stream().noneMatch(message -> message.contains("бюджета")));
        assertTrue(messages(notifications).stream().noneMatch(message -> message.contains("превышают")));
    }

    private List<String> messages(List<Notification> notifications) {
        return notifications.stream().map(Notification::message).toList();
    }
}
