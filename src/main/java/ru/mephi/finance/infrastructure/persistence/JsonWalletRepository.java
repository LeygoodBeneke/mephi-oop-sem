package ru.mephi.finance.infrastructure.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.exception.StorageException;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.core.port.WalletRepository;
import ru.mephi.finance.infrastructure.persistence.dto.WalletFileDto;

public final class JsonWalletRepository implements WalletRepository {

    private final Path directory;
    private final ObjectMapper mapper;

    public JsonWalletRepository(Path dataDir, ObjectMapper mapper) {
        this.directory = dataDir.resolve("wallets");
        this.mapper = mapper;
    }

    @Override
    public Optional<Wallet> findByOwner(String login) {
        Path file = directory.resolve(login + ".json");
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            WalletFileDto dto = mapper.readValue(Files.readString(file), WalletFileDto.class);
            if (dto.formatVersion() != WalletFileDto.CURRENT_VERSION) {
                throw new DomainException("неподдерживаемая версия формата кошелька");
            }
            return Optional.of(WalletMapper.toModel(dto));
        } catch (IOException | DomainException exception) {
            throw new StorageException(
                "не удалось прочитать кошелёк " + file.getFileName() + ": " + exception.getMessage());
        }
    }

    @Override
    public void save(Wallet wallet) {
        Path file = directory.resolve(wallet.owner() + ".json");
        try {
            Files.createDirectories(directory);
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(WalletMapper.toDto(wallet));
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, json);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new StorageException(
                "не удалось сохранить кошелёк " + file.getFileName() + ": " + exception.getMessage());
        }
    }
}
