package ru.mephi.finance.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.exception.DomainException;

class WalletTest {

    private static final Instant NOW = Instant.parse("2026-11-14T12:00:00Z");

    @Test
    void computesBalance() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.INCOME, "Зарплата", new BigDecimal("1000"), NOW, "");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("300"), NOW, "");

        assertEquals(new BigDecimal("700.00"), wallet.balance());
        assertEquals(new BigDecimal("300.00"), wallet.total(TransactionType.EXPENSE, null, Set.of()));
    }

    @Test
    void findsCategoriesCaseInsensitively() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("300"), NOW, "");

        assertEquals("Еда", wallet.requireCategory("еДА").name());
    }

    @Test
    void renameMovesTransactionsAndBudget() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("300"), NOW, "");
        wallet.setBudget("Еда", new BigDecimal("4000"));

        wallet.renameCategory("Еда", "Продукты");

        assertEquals(List.of("Продукты"), wallet.categories().stream().map(Category::name).toList());
        assertEquals("Продукты", wallet.transactions().get(0).category());
        assertEquals(new BigDecimal("4000.00"), wallet.budget("Продукты").orElseThrow().limit());
        assertEquals(new BigDecimal("300.00"), wallet.spent("Продукты"));
    }

    @Test
    void rejectsRemovingCategoryWithOperations() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда", new BigDecimal("300"), NOW, "");

        assertThrows(DomainException.class, () -> wallet.removeCategory("Еда"));
    }

    @Test
    void removesEmptyCategoryTogetherWithBudget() {
        Wallet wallet = new Wallet("alice");
        wallet.addCategory("Развлечения", TransactionType.EXPENSE);
        wallet.setBudget("Развлечения", new BigDecimal("3000"));

        wallet.removeCategory("Развлечения");

        assertEquals(List.of(), wallet.categories());
        assertEquals(List.of(), wallet.budgets());
    }

    @Test
    void budgetIsAllowedOnlyForExpenseCategories() {
        Wallet wallet = new Wallet("alice");
        wallet.addCategory("Зарплата", TransactionType.INCOME);

        assertThrows(DomainException.class, () -> wallet.setBudget("Зарплата", new BigDecimal("1000")));
    }

    @Test
    void rejectsCategoryTypeConflict() {
        Wallet wallet = new Wallet("alice");
        wallet.addCategory("Бонус", TransactionType.INCOME);

        assertThrows(DomainException.class,
            () -> wallet.addTransaction(TransactionType.EXPENSE, "Бонус", new BigDecimal("100"), NOW, ""));
    }
}
