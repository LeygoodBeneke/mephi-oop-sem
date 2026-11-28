package ru.mephi.finance.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.User;
import ru.mephi.finance.support.Fixtures;

class AuthServiceTest {

    private Fixtures.Services services;

    @BeforeEach
    void setUp() {
        services = Fixtures.services();
    }

    @Test
    void registerCreatesUserAndEmptyWallet() {
        services.auth().register("alice", "secret123");

        assertTrue(services.users().findByLogin("Alice").isPresent());
        assertTrue(services.wallets().contains("alice"));
    }

    @Test
    void rejectsDuplicateLoginRegardlessOfCase() {
        services.auth().register("alice", "secret123");

        assertThrows(DomainException.class, () -> services.auth().register("ALICE", "other123"));
    }

    @Test
    void rejectsWrongPassword() {
        services.auth().register("alice", "secret123");

        assertThrows(DomainException.class, () -> services.auth().login("alice", "wrong123"));
    }

    @Test
    void logoutClosesSession() {
        services.auth().register("alice", "secret123");
        services.auth().login("alice", "secret123");

        services.auth().logout();

        assertThrows(DomainException.class, () -> services.auth().requireWallet());
    }

    @Test
    void loginLoadsPersistedWallet() {
        services.auth().register("alice", "secret123");
        services.auth().login("alice", "secret123");
        services.walletService().addExpense("Еда", new BigDecimal("300"));
        services.auth().logout();

        LoginResult result = services.auth().login("alice", "secret123");

        assertEquals(new BigDecimal("-300.00"), result.wallet().balance());
        assertEquals(1, result.wallet().transactions().size());
    }

    @Test
    void keepsUsersIsolated() {
        services.auth().register("alice", "secret123");
        services.auth().register("bob", "secret123");
        services.auth().login("alice", "secret123");
        services.walletService().addExpense("Еда", new BigDecimal("500"));
        services.auth().login("bob", "secret123");

        assertEquals(new BigDecimal("0.00"), services.auth().requireWallet().balance());

        services.auth().login("alice", "secret123");
        assertEquals(new BigDecimal("-500.00"), services.auth().requireWallet().balance());
    }

    @Test
    void storesPasswordAsHash() {
        services.auth().register("alice", "secret123");
        User stored = services.users().findByLogin("alice").orElseThrow();

        assertNotEquals("secret123", stored.passwordHash());
        assertTrue(stored.passwordHash().length() > 20);
    }
}
