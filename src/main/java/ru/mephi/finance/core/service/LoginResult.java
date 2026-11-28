package ru.mephi.finance.core.service;

import java.util.List;
import ru.mephi.finance.core.model.User;
import ru.mephi.finance.core.model.Wallet;

public record LoginResult(User user, Wallet wallet, List<String> warnings) {
}
