package ru.mephi.finance.infrastructure.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.exception.StorageException;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.infrastructure.persistence.dto.WalletFileDto;

public final class SnapshotService {

    private final ObjectMapper mapper;

    public SnapshotService(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void export(Wallet wallet, Path file) {
        Path parent = file.toAbsolutePath().getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new StorageException("каталог для экспорта не найден: " + parent);
        }
        try {
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(WalletMapper.toDto(wallet));
            Files.writeString(file, json);
        } catch (IOException exception) {
            throw new StorageException("не удалось записать файл " + file + ": " + exception.getMessage());
        }
    }

    public Wallet read(Path file) {
        if (!Files.exists(file)) {
            throw new DomainException("файл не найден: " + file);
        }
        try {
            WalletFileDto dto = mapper.readValue(Files.readString(file), WalletFileDto.class);
            if (dto.formatVersion() != WalletFileDto.CURRENT_VERSION) {
                throw new DomainException(
                    "несовместимый формат снимка: formatVersion=" + dto.formatVersion());
            }
            return WalletMapper.toModel(dto);
        } catch (IOException exception) {
            throw new DomainException("не удалось прочитать снимок " + file + ": " + exception.getMessage());
        }
    }
}
