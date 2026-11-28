package ru.mephi.finance.support;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.core.port.WalletRepository;

public final class InMemoryWalletRepository implements WalletRepository {

    private final Map<String, Wallet> wallets = new LinkedHashMap<>();

    @Override
    public Optional<Wallet> findByOwner(String login) {
        return Optional.ofNullable(wallets.get(login));
    }

    @Override
    public void save(Wallet wallet) {
        wallets.put(wallet.owner(), wallet);
    }

    public boolean contains(String login) {
        return wallets.containsKey(login);
    }
}
