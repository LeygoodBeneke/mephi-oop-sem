package ru.mephi.finance.infrastructure.persistence.dto;

import java.util.List;
import ru.mephi.finance.core.model.User;

public record UsersFileDto(int formatVersion, List<UserDto> users) {

    public static final int CURRENT_VERSION = 1;

    public record UserDto(String login, String salt, String passwordHash) {

        public static UserDto from(User user) {
            return new UserDto(user.login(), user.salt(), user.passwordHash());
        }

        public User toModel() {
            return new User(login, salt, passwordHash);
        }
    }
}
