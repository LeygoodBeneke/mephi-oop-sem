package ru.mephi.finance.infrastructure.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.exception.StorageException;
import ru.mephi.finance.core.model.User;
import ru.mephi.finance.core.port.UserRepository;
import ru.mephi.finance.infrastructure.persistence.dto.UsersFileDto;
import ru.mephi.finance.infrastructure.persistence.dto.UsersFileDto.UserDto;

public final class JsonUserRepository implements UserRepository {

    private final Path file;
    private final ObjectMapper mapper;
    private final Map<String, User> users = new LinkedHashMap<>();
    private final List<String> warnings = new ArrayList<>();

    public JsonUserRepository(Path dataDir, ObjectMapper mapper) {
        this.file = dataDir.resolve("users.json");
        this.mapper = mapper;
        load();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            UsersFileDto dto = mapper.readValue(Files.readString(file), UsersFileDto.class);
            if (dto.formatVersion() != UsersFileDto.CURRENT_VERSION) {
                throw new DomainException("неподдерживаемая версия формата users.json");
            }
            for (UserDto user : dto.users() == null ? List.<UserDto>of() : dto.users()) {
                users.put(key(user.login()), user.toModel());
            }
        } catch (IOException | RuntimeException exception) {
            warnings.add("не удалось прочитать users.json: " + exception.getMessage());
        }
    }

    @Override
    public Optional<User> findByLogin(String login) {
        if (login == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(users.get(key(login)));
    }

    @Override
    public List<User> users() {
        return List.copyOf(users.values());
    }

    @Override
    public void save(User user) {
        users.put(key(user.login()), user);
        write();
    }

    @Override
    public List<String> warnings() {
        return List.copyOf(warnings);
    }

    private void write() {
        try {
            Files.createDirectories(file.getParent());
            UsersFileDto dto = new UsersFileDto(
                UsersFileDto.CURRENT_VERSION,
                users.values().stream().map(UserDto::from).toList()
            );
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(dto);
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, json);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new StorageException("не удалось сохранить users.json: " + exception.getMessage());
        }
    }

    private static String key(String login) {
        return login.trim().toLowerCase(Locale.ROOT);
    }
}
