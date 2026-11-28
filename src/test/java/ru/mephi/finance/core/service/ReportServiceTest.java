package ru.mephi.finance.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.model.Period;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.core.service.Report.BudgetStatus;
import ru.mephi.finance.support.Fixtures;

class ReportServiceTest {

    private final ReportService reports = new ReportService();

    private Wallet taskWallet() {
        Wallet wallet = new Wallet("alice");
        Instant now = Fixtures.NOW;
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("300"), now, "");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("500"), now, "");
        wallet.addTransaction(TransactionType.EXPENSE, "Развлечения", new BigDecimal("3000"), now, "");
        wallet.addTransaction(TransactionType.EXPENSE, "Коммунальные услуги", new BigDecimal("3000"), now, "");
        wallet.addTransaction(TransactionType.EXPENSE, "Такси", new BigDecimal("1500"), now, "");
        wallet.addTransaction(TransactionType.INCOME, "Зарплата", new BigDecimal("20000"), now, "");
        wallet.addTransaction(TransactionType.INCOME, "Зарплата", new BigDecimal("40000"), now, "");
        wallet.addTransaction(TransactionType.INCOME, "Бонус", new BigDecimal("3000"), now, "");
        wallet.setBudget("Еда", new BigDecimal("4000"));
        wallet.setBudget("Развлечения", new BigDecimal("3000"));
        wallet.setBudget("Коммунальные услуги", new BigDecimal("2500"));
        return wallet;
    }

    @Test
    void totalsMatchTaskExample() {
        Report report = reports.report(taskWallet(), List.of(), Period.all());

        assertEquals(new BigDecimal("63000.00"), report.income());
        assertEquals(new BigDecimal("8300.00"), report.expense());
        assertEquals(new BigDecimal("54700.00"), report.balance());
    }

    @Test
    void budgetRemainingMatchesTaskExample() {
        Report report = reports.report(taskWallet(), List.of(), Period.all());

        assertEquals(new BigDecimal("3200.00"), remaining(report, "Еда"));
        assertEquals(new BigDecimal("0.00"), remaining(report, "Развлечения"));
        assertEquals(new BigDecimal("-500.00"), remaining(report, "Коммунальные услуги"));
    }

    @Test
    void countsSelectedCategories() {
        Report report = reports.report(taskWallet(), List.of("Еда", "Такси"), Period.all());

        assertEquals(new BigDecimal("2300.00"), report.expense());
        assertEquals(2, report.expenseCategories().size());
        assertTrue(report.expenseCategories().stream().anyMatch(row -> "Еда".equals(row.category())));
    }

    @Test
    void rejectsUnknownCategory() {
        assertThrows(DomainException.class,
            () -> reports.report(taskWallet(), List.of("Еда", "Отпуск"), Period.all()));
    }

    @Test
    void notifiesCategoryWithoutOperations() {
        Wallet wallet = taskWallet();
        wallet.addCategory("Отпуск", TransactionType.EXPENSE);

        Report report = reports.report(wallet, List.of("Отпуск"), Period.all());

        assertEquals(new BigDecimal("0.00"), report.expense());
        assertTrue(messages(report).contains("операций по категории нет: Отпуск"));
    }

    @Test
    void filtersByPeriod() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда",
            new BigDecimal("100"), Instant.parse("2026-10-05T10:00:00Z"), "");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда",
            new BigDecimal("200"), Instant.parse("2026-11-05T10:00:00Z"), "");

        Report report = reports.report(wallet, List.of(),
            new Period(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)));

        assertEquals(new BigDecimal("200.00"), report.expense());
    }

    @Test
    void notifiesEmptyPeriod() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда",
            new BigDecimal("100"), Instant.parse("2026-10-05T10:00:00Z"), "");

        Report report = reports.report(wallet, List.of(),
            new Period(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)));

        assertTrue(messages(report).contains("за выбранный период операций нет"));
    }

    @Test
    void notifiesEmptyWallet() {
        Report report = reports.report(new Wallet("alice"), List.of(), Period.all());

        assertTrue(messages(report).contains("операций пока нет"));
    }

    @Test
    void budgetStatusesIncludeSpentAndRemaining() {
        List<BudgetStatus> statuses = reports.budgetStatuses(taskWallet());

        assertEquals(3, statuses.size());
        BudgetStatus food = statuses.stream()
            .filter(status -> "Еда".equals(status.category()))
            .findFirst()
            .orElseThrow();
        assertEquals(new BigDecimal("4000.00"), food.limit());
        assertEquals(new BigDecimal("800.00"), food.spent());
        assertEquals(new BigDecimal("3200.00"), food.remaining());
    }

    private BigDecimal remaining(Report report, String category) {
        return report.budgets().stream()
            .filter(status -> category.equals(status.category()))
            .findFirst()
            .orElseThrow()
            .remaining();
    }

    private List<String> messages(Report report) {
        return report.notifications().stream().map(Notification::message).toList();
    }
}
