package ru.mephi.finance.support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import ru.mephi.finance.core.service.AuthService;
import ru.mephi.finance.core.service.ReportService;
import ru.mephi.finance.core.service.WalletService;
import ru.mephi.finance.infrastructure.security.Pbkdf2PasswordHasher;

public final class Fixtures {

    public static final Instant NOW = Instant.parse("2026-11-14T12:00:00Z");

    private Fixtures() {
    }

    public static Services services() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        InMemoryWalletRepository wallets = new InMemoryWalletRepository();
        AuthService auth = new AuthService(users, wallets, new Pbkdf2PasswordHasher());
        WalletService walletService = new WalletService(
            auth,
            users,
            wallets,
            Clock.fixed(NOW, ZoneOffset.UTC)
        );
        return new Services(users, wallets, auth, walletService, new ReportService());
    }

    public record Services(
        InMemoryUserRepository users,
        InMemoryWalletRepository wallets,
        AuthService auth,
        WalletService walletService,
        ReportService reports
    ) {

        public Services withUser(String login) {
            auth.register(login, "secret123");
            auth.login(login, "secret123");
            return this;
        }
    }
}
