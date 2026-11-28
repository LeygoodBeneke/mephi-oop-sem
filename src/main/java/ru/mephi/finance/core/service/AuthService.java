package ru.mephi.finance.core.service;

import java.util.ArrayList;
import java.util.List;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.exception.StorageException;
import ru.mephi.finance.core.model.User;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.core.port.PasswordHasher;
import ru.mephi.finance.core.port.UserRepository;
import ru.mephi.finance.core.port.WalletRepository;
import ru.mephi.finance.core.validation.Validation;

public final class AuthService {

    private final UserRepository users;
    private final WalletRepository wallets;
    private final PasswordHasher hasher;

    private User current;
    private Wallet wallet;

    public AuthService(UserRepository users, WalletRepository wallets, PasswordHasher hasher) {
        this.users = users;
        this.wallets = wallets;
        this.hasher = hasher;
    }

    public User register(String login, String password) {
        String validLogin = Validation.login(login);
        String validPassword = Validation.password(password);
        if (users.findByLogin(validLogin).isPresent()) {
            throw new DomainException("пользователь уже существует: " + validLogin);
        }
        String salt = hasher.newSalt();
        User user = new User(validLogin, salt, hasher.hash(validPassword, salt));
        users.save(user);
        wallets.save(new Wallet(user.login()));
        return user;
    }

    public LoginResult login(String login, String password) {
        if (login == null || login.isBlank() || password == null || password.isEmpty()) {
            throw new DomainException("неверный логин или пароль");
        }
        User user = users.findByLogin(login)
            .filter(candidate -> hasher.matches(password, candidate.salt(), candidate.passwordHash()))
            .orElseThrow(() -> new DomainException("неверный логин или пароль"));
        List<String> warnings = new ArrayList<>();
        Wallet loaded;
        try {
            loaded = wallets.findByOwner(user.login()).orElseGet(() -> new Wallet(user.login()));
        } catch (StorageException exception) {
            loaded = new Wallet(user.login());
            warnings.add(exception.getMessage());
        }
        current = user;
        wallet = loaded;
        return new LoginResult(user, wallet, warnings);
    }

    public void logout() {
        saveCurrent();
        current = null;
        wallet = null;
    }

    public User requireUser() {
        if (current == null) {
            throw new DomainException("сначала войдите или зарегистрируйтесь");
        }
        return current;
    }

    public Wallet requireWallet() {
        if (wallet == null) {
            throw new DomainException("сначала войдите или зарегистрируйтесь");
        }
        return wallet;
    }

    public boolean isAuthenticated() {
        return current != null;
    }

    public void saveCurrent() {
        if (wallet != null) {
            wallets.save(wallet);
        }
    }
}
