package ru.mephi.finance.core.port;

import java.util.Optional;
import ru.mephi.finance.core.model.Wallet;

public interface WalletRepository {

    Optional<Wallet> findByOwner(String login);

    void save(Wallet wallet);
}
