package ru.mephi.finance.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Transaction;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.support.Fixtures;

class WalletServiceTest {

    private Fixtures.Services services;

    @BeforeEach
    void setUp() {
        services = Fixtures.services();
        services.auth().register("alice", "secret123");
        services.auth().login("alice", "secret123");
    }

    @Test
    void addsIncomeAndExpense() {
        services.walletService().addIncome("Зарплата", new BigDecimal("1000"));
        OperationResult result = services.walletService().addExpense("Еда", new BigDecimal("300"));

        assertEquals(new BigDecimal("700.00"), result.balance());
        assertEquals(2, services.auth().requireWallet().transactions().size());
    }

    @Test
    void createsCategoryAutomatically() {
        services.walletService().addExpense("Такси", new BigDecimal("1500"));

        assertEquals(TransactionType.EXPENSE,
            services.auth().requireWallet().requireCategory("Такси").type());
    }

    @Test
    void rejectsEmptyCategoryName() {
        assertThrows(DomainException.class,
            () -> services.walletService().addExpense("  ", new BigDecimal("100")));
    }

    @Test
    void historyReturnsNewestFirst() {
        services.walletService().addExpense("Еда", new BigDecimal("300"));
        services.walletService().addExpense("Еда", new BigDecimal("500"));
        services.walletService().addExpense("Еда", new BigDecimal("3000"));

        List<Transaction> history = services.walletService().history(2);

        assertEquals(2, history.size());
        assertEquals(new BigDecimal("3000.00"), history.get(0).amount());
        assertEquals(new BigDecimal("500.00"), history.get(1).amount());
    }

    @Test
    void setsAndUpdatesBudget() {
        services.walletService().addCategory("Еда", TransactionType.EXPENSE);
        services.walletService().setBudget("Еда", new BigDecimal("4000"));
        services.walletService().setBudget("Еда", new BigDecimal("5000"));

        assertEquals(1, services.auth().requireWallet().budgets().size());
        assertEquals(new BigDecimal("5000.00"),
            services.auth().requireWallet().budget("Еда").orElseThrow().limit());
    }

    @Test
    void rejectsBudgetForUnknownCategory() {
        assertThrows(DomainException.class,
            () -> services.walletService().setBudget("Отпуск", new BigDecimal("10000")));
    }

    @Test
    void rejectsRemovingCategoryWithOperations() {
        services.walletService().addExpense("Еда", new BigDecimal("300"));

        assertThrows(DomainException.class, () -> services.walletService().removeCategory("Еда"));
    }

    @Test
    void transferMovesMoneyBetweenWallets() {
        services.walletService().addIncome("Зарплата", new BigDecimal("10000"));
        services.auth().register("bob", "secret123");

        services.walletService().transfer("bob", new BigDecimal("2000"));

        assertEquals(new BigDecimal("8000.00"), services.auth().requireWallet().balance());
        assertEquals(new BigDecimal("2000.00"), services.wallets().findByOwner("bob")
            .orElseThrow().balance());
        assertEquals(new BigDecimal("2000.00"), services.wallets().findByOwner("bob")
            .orElseThrow().total(TransactionType.INCOME, null, Set.of("Перевод от alice")));
    }

    @Test
    void transferRejectsInsufficientFunds() {
        services.walletService().addIncome("Зарплата", new BigDecimal("1000"));

        assertThrows(DomainException.class,
            () -> services.walletService().transfer("bob", new BigDecimal("2000")));
    }

    @Test
    void transferRejectsUnknownRecipient() {
        services.walletService().addIncome("Зарплата", new BigDecimal("1000"));

        assertThrows(DomainException.class,
            () -> services.walletService().transfer("nobody", new BigDecimal("100")));
    }

    @Test
    void transferRejectsSelf() {
        services.walletService().addIncome("Зарплата", new BigDecimal("1000"));

        assertThrows(DomainException.class,
            () -> services.walletService().transfer("alice", new BigDecimal("100")));
    }

    @Test
    void failedTransferDoesNotChangeWallets() {
        services.walletService().addIncome("Зарплата", new BigDecimal("1000"));

        assertThrows(DomainException.class,
            () -> services.walletService().transfer("nobody", new BigDecimal("100")));

        assertEquals(new BigDecimal("1000.00"), services.auth().requireWallet().balance());
        assertTrue(services.auth().requireWallet().category("Перевод").isEmpty());
    }
}
