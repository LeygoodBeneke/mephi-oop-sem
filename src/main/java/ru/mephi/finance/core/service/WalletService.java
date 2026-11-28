package ru.mephi.finance.core.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Budget;
import ru.mephi.finance.core.model.Category;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Transaction;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.core.model.User;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.core.port.UserRepository;
import ru.mephi.finance.core.port.WalletRepository;
import ru.mephi.finance.core.validation.Validation;

public final class WalletService {

    public static final String TRANSFER_CATEGORY = "Перевод";

    private final AuthService auth;
    private final UserRepository users;
    private final WalletRepository wallets;
    private final Clock clock;

    public WalletService(AuthService auth, UserRepository users, WalletRepository wallets, Clock clock) {
        this.auth = auth;
        this.users = users;
        this.wallets = wallets;
        this.clock = clock;
    }

    public OperationResult addIncome(String category, BigDecimal amount) {
        return add(TransactionType.INCOME, category, amount);
    }

    public OperationResult addExpense(String category, BigDecimal amount) {
        return add(TransactionType.EXPENSE, category, amount);
    }

    private OperationResult add(TransactionType type, String category, BigDecimal amount) {
        Wallet wallet = auth.requireWallet();
        String name = Validation.categoryName(category);
        Transaction transaction = wallet.addTransaction(type, name, amount, clock.instant(), "");
        wallets.save(wallet);
        return new OperationResult(
            transaction,
            NotificationRules.afterOperation(wallet, transaction),
            wallet.balance()
        );
    }

    public List<Transaction> history(int limit) {
        Wallet wallet = auth.requireWallet();
        List<Transaction> all = wallet.transactions();
        int from = Math.max(0, all.size() - limit);
        List<Transaction> tail = new ArrayList<>(all.subList(from, all.size()));
        Collections.reverse(tail);
        return tail;
    }

    public Category addCategory(String name, TransactionType type) {
        Wallet wallet = auth.requireWallet();
        Category category = wallet.addCategory(Validation.categoryName(name), type);
        wallets.save(wallet);
        return category;
    }

    public void renameCategory(String oldName, String newName) {
        Wallet wallet = auth.requireWallet();
        wallet.renameCategory(
            Validation.categoryName(oldName),
            Validation.categoryName(newName)
        );
        wallets.save(wallet);
    }

    public void removeCategory(String name) {
        Wallet wallet = auth.requireWallet();
        wallet.removeCategory(Validation.categoryName(name));
        wallets.save(wallet);
    }

    public Budget setBudget(String category, BigDecimal limit) {
        Wallet wallet = auth.requireWallet();
        Budget budget = wallet.setBudget(Validation.categoryName(category), limit);
        wallets.save(wallet);
        return budget;
    }

    public void removeBudget(String category) {
        Wallet wallet = auth.requireWallet();
        wallet.removeBudget(Validation.categoryName(category));
        wallets.save(wallet);
    }

    public OperationResult transfer(String recipientLogin, BigDecimal amount) {
        User sender = auth.requireUser();
        Wallet source = auth.requireWallet();
        User recipient = users.findByLogin(recipientLogin)
            .orElseThrow(() -> new DomainException("пользователь не найден: " + recipientLogin));
        if (recipient.login().equalsIgnoreCase(sender.login())) {
            throw new DomainException("нельзя перевести деньги самому себе");
        }
        if (source.balance().compareTo(amount) < 0) {
            throw new DomainException("недостаточно средств: баланс " + Money.format(source.balance()));
        }
        String incomeCategory = "Перевод от " + source.owner();
        source.checkCategoryCompatible(TRANSFER_CATEGORY, TransactionType.EXPENSE);
        Wallet target = wallets.findByOwner(recipient.login())
            .orElseGet(() -> new Wallet(recipient.login()));
        target.checkCategoryCompatible(incomeCategory, TransactionType.INCOME);
        Instant now = clock.instant();
        Transaction outgoing = source.addTransaction(
            TransactionType.EXPENSE,
            TRANSFER_CATEGORY,
            amount,
            now,
            "перевод для " + target.owner()
        );
        target.addTransaction(TransactionType.INCOME, incomeCategory, amount, now, "перевод от " + source.owner());
        wallets.save(source);
        wallets.save(target);
        return new OperationResult(
            outgoing,
            NotificationRules.afterOperation(source, outgoing),
            source.balance()
        );
    }

    public void replaceCurrentWallet(Wallet imported) {
        Wallet wallet = auth.requireWallet();
        wallet.replaceState(imported);
        wallets.save(wallet);
    }

    public void saveCurrent() {
        auth.saveCurrent();
    }
}
