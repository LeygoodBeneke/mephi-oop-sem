package ru.mephi.finance.core.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import ru.mephi.finance.core.exception.DomainException;

public final class Wallet {

    private final String owner;
    private final List<Transaction> transactions = new ArrayList<>();
    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final Map<String, Budget> budgets = new LinkedHashMap<>();

    public Wallet(String owner) {
        if (owner == null || owner.isBlank()) {
            throw new DomainException("владелец кошелька не задан");
        }
        this.owner = owner;
    }

    public String owner() {
        return owner;
    }

    public List<Transaction> transactions() {
        return List.copyOf(transactions);
    }

    public List<Category> categories() {
        return List.copyOf(categories.values());
    }

    public List<Budget> budgets() {
        return List.copyOf(budgets.values());
    }

    public Transaction addTransaction(
        TransactionType type,
        String categoryName,
        BigDecimal amount,
        Instant timestamp,
        String note
    ) {
        Category category = prepareCategory(categoryName, type);
        Transaction transaction = Transaction.create(type, category.name(), amount, timestamp, note);
        transactions.add(transaction);
        return transaction;
    }

    public Category prepareCategory(String name, TransactionType type) {
        Category existing = categories.get(key(name));
        if (existing != null) {
            checkCategoryCompatible(name, type);
            return existing;
        }
        Category created = new Category(name, type);
        categories.put(key(created.name()), created);
        return created;
    }

    public void checkCategoryCompatible(String name, TransactionType type) {
        Category existing = categories.get(key(name));
        if (existing != null && existing.type() != type) {
            throw new DomainException("категория " + existing.name()
                + " уже существует с типом " + existing.type().label());
        }
    }

    public Category addCategory(String name, TransactionType type) {
        Category candidate = new Category(name, type);
        if (categories.containsKey(key(candidate.name()))) {
            throw new DomainException("категория уже существует: " + candidate.name());
        }
        categories.put(key(candidate.name()), candidate);
        return candidate;
    }

    public void renameCategory(String oldName, String newName) {
        Category existing = requireCategory(oldName);
        Category renamed = new Category(newName, existing.type());
        if (categories.containsKey(key(renamed.name())) && !key(renamed.name()).equals(key(existing.name()))) {
            throw new DomainException("категория уже существует: " + renamed.name());
        }
        Map<String, Category> updated = new LinkedHashMap<>();
        categories.forEach((storedKey, category) -> {
            if (storedKey.equals(key(existing.name()))) {
                updated.put(key(renamed.name()), renamed);
            } else {
                updated.put(storedKey, category);
            }
        });
        categories.clear();
        categories.putAll(updated);
        for (int index = 0; index < transactions.size(); index++) {
            Transaction transaction = transactions.get(index);
            if (transaction.category().equalsIgnoreCase(existing.name())) {
                transactions.set(index, transaction.withCategory(renamed.name()));
            }
        }
        Budget budget = budgets.remove(key(existing.name()));
        if (budget != null) {
            budgets.put(key(renamed.name()), new Budget(renamed.name(), budget.limit()));
        }
    }

    public void removeCategory(String name) {
        Category category = requireCategory(name);
        boolean used = transactions.stream()
            .anyMatch(transaction -> transaction.category().equalsIgnoreCase(category.name()));
        if (used) {
            throw new DomainException("нельзя удалить категорию " + category.name()
                + ": по ней есть операции");
        }
        categories.remove(key(category.name()));
        budgets.remove(key(category.name()));
    }

    public Budget setBudget(String categoryName, BigDecimal limit) {
        Category category = requireCategory(categoryName);
        if (category.type() != TransactionType.EXPENSE) {
            throw new DomainException("бюджет можно задать только для категории расходов: "
                + category.name());
        }
        Budget budget = new Budget(category.name(), limit);
        budgets.put(key(category.name()), budget);
        return budget;
    }

    public void removeBudget(String categoryName) {
        Category category = requireCategory(categoryName);
        Budget removed = budgets.remove(key(category.name()));
        if (removed == null) {
            throw new DomainException("бюджет для категории " + category.name() + " не задан");
        }
    }

    public Optional<Category> category(String name) {
        return Optional.ofNullable(categories.get(key(name)));
    }

    public Optional<Budget> budget(String categoryName) {
        return Optional.ofNullable(budgets.get(key(categoryName)));
    }

    public Category requireCategory(String name) {
        return category(name)
            .orElseThrow(() -> new DomainException("категория не найдена: " + name));
    }

    public BigDecimal total(TransactionType type, Period period, Set<String> categoryNames) {
        Set<String> keys = categoryNames.stream().map(Wallet::key).collect(Collectors.toSet());
        return transactions.stream()
            .filter(transaction -> transaction.type() == type)
            .filter(transaction -> period == null || period.contains(transaction.timestamp()))
            .filter(transaction -> keys.isEmpty() || keys.contains(key(transaction.category())))
            .map(Transaction::amount)
            .reduce(Money.ZERO, BigDecimal::add);
    }

    public BigDecimal balance() {
        return total(TransactionType.INCOME, null, Set.of())
            .subtract(total(TransactionType.EXPENSE, null, Set.of()));
    }

    public BigDecimal spent(String categoryName) {
        return total(TransactionType.EXPENSE, null, Set.of(categoryName));
    }

    public boolean isEmpty() {
        return transactions.isEmpty();
    }

    public void replaceState(Wallet source) {
        transactions.clear();
        transactions.addAll(source.transactions);
        categories.clear();
        categories.putAll(source.categories);
        budgets.clear();
        budgets.putAll(source.budgets);
    }

    static String key(String name) {
        if (name == null) {
            throw new DomainException("имя категории не задано");
        }
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
