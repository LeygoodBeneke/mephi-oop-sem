package ru.mephi.finance.core.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Budget;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.model.Period;
import ru.mephi.finance.core.model.Transaction;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.core.service.Report.BudgetStatus;
import ru.mephi.finance.core.service.Report.CategoryTotal;

public final class ReportService {

    public Report report(Wallet wallet, List<String> requestedCategories, Period period) {
        Set<String> selected = resolveCategories(wallet, requestedCategories);
        BigDecimal income = wallet.total(TransactionType.INCOME, period, selected);
        BigDecimal expense = wallet.total(TransactionType.EXPENSE, period, selected);
        return new Report(
            income,
            expense,
            income.subtract(expense),
            totals(wallet, TransactionType.INCOME, selected, period),
            totals(wallet, TransactionType.EXPENSE, selected, period),
            statuses(wallet, selected, period),
            notifications(wallet, selected, period, income, expense),
            !wallet.isEmpty()
        );
    }

    public List<BudgetStatus> budgetStatuses(Wallet wallet) {
        return statuses(wallet, Set.of(), null);
    }

    private Set<String> resolveCategories(Wallet wallet, List<String> requested) {
        Set<String> selected = new LinkedHashSet<>();
        List<String> missing = new ArrayList<>();
        for (String name : requested) {
            wallet.category(name).ifPresentOrElse(
                category -> selected.add(category.name()),
                () -> missing.add(name)
            );
        }
        if (!missing.isEmpty()) {
            throw new DomainException("категория не найдена: " + String.join(", ", missing));
        }
        return selected;
    }

    private List<CategoryTotal> totals(
        Wallet wallet,
        TransactionType type,
        Set<String> selected,
        Period period
    ) {
        Map<String, BigDecimal> grouped = new TreeMap<>();
        wallet.transactions().stream()
            .filter(transaction -> transaction.type() == type)
            .filter(transaction -> period == null || period.contains(transaction.timestamp()))
            .filter(transaction -> matches(selected, transaction))
            .forEach(transaction -> grouped.merge(transaction.category(), transaction.amount(), BigDecimal::add));
        for (String name : selected) {
            wallet.category(name)
                .filter(category -> category.type() == type)
                .ifPresent(category -> grouped.putIfAbsent(category.name(), Money.ZERO));
        }
        return grouped.entrySet().stream()
            .map(entry -> new CategoryTotal(entry.getKey(), entry.getValue()))
            .toList();
    }

    private boolean matches(Set<String> selected, Transaction transaction) {
        if (selected.isEmpty()) {
            return true;
        }
        return selected.stream().anyMatch(name -> name.equalsIgnoreCase(transaction.category()));
    }

    private List<BudgetStatus> statuses(Wallet wallet, Set<String> selected, Period period) {
        return wallet.budgets().stream()
            .filter(budget -> selected.isEmpty() || contains(selected, budget.category()))
            .sorted(Comparator.comparing(Budget::category))
            .map(budget -> status(wallet, budget, period))
            .toList();
    }

    private BudgetStatus status(Wallet wallet, Budget budget, Period period) {
        BigDecimal spent = wallet.total(TransactionType.EXPENSE, period, Set.of(budget.category()));
        return new BudgetStatus(
            budget.category(),
            budget.limit(),
            spent,
            budget.limit().subtract(spent)
        );
    }

    private boolean contains(Set<String> names, String candidate) {
        return names.stream().anyMatch(name -> name.equalsIgnoreCase(candidate));
    }

    private List<Notification> notifications(
        Wallet wallet,
        Set<String> selected,
        Period period,
        BigDecimal income,
        BigDecimal expense
    ) {
        List<Notification> notifications = new ArrayList<>();
        if (wallet.isEmpty()) {
            notifications.add(Notification.info("операций пока нет"));
            return notifications;
        }
        if (income.signum() == 0 && expense.signum() == 0) {
            notifications.add(Notification.info("за выбранный период операций нет"));
        }
        for (String name : selected) {
            boolean hasOperations = wallet.transactions().stream()
                .anyMatch(transaction -> transaction.category().equalsIgnoreCase(name)
                    && (period == null || period.contains(transaction.timestamp())));
            if (!hasOperations) {
                notifications.add(Notification.info("операций по категории нет: " + name));
            }
        }
        return notifications;
    }
}
