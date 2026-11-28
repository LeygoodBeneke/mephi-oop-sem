package ru.mephi.finance.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import ru.mephi.finance.core.model.User;
import ru.mephi.finance.core.port.UserRepository;

public final class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> users = new LinkedHashMap<>();

    @Override
    public Optional<User> findByLogin(String login) {
        if (login == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(users.get(login.trim().toLowerCase(Locale.ROOT)));
    }

    @Override
    public List<User> users() {
        return List.copyOf(users.values());
    }

    @Override
    public void save(User user) {
        users.put(user.login().toLowerCase(Locale.ROOT), user);
    }

    @Override
    public List<String> warnings() {
        return new ArrayList<>();
    }
}
