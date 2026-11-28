package ru.mephi.finance.core.port;

import java.util.List;
import java.util.Optional;
import ru.mephi.finance.core.model.User;

public interface UserRepository {

    Optional<User> findByLogin(String login);

    List<User> users();

    void save(User user);

    List<String> warnings();
}
