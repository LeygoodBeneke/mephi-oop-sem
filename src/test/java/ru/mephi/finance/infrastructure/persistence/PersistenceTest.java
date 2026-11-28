package ru.mephi.finance.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.exception.StorageException;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.core.model.User;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.support.Fixtures;

class PersistenceTest {

    @TempDir
    Path dataDir;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void savesAndReloadsUsers() {
        JsonUserRepository repository = new JsonUserRepository(dataDir, mapper);
        repository.save(new User("alice", "c2FsdA==", "aGFzaA=="));

        JsonUserRepository reloaded = new JsonUserRepository(dataDir, mapper);
        Optional<User> user = reloaded.findByLogin("ALICE");

        assertTrue(user.isPresent());
        assertEquals("aGFzaA==", user.orElseThrow().passwordHash());
    }

    @Test
    void warnsOnCorruptedUsersFile() throws IOException {
        Files.createDirectories(dataDir);
        Files.writeString(dataDir.resolve("users.json"), "{not json");

        JsonUserRepository repository = new JsonUserRepository(dataDir, mapper);

        assertFalse(repository.warnings().isEmpty());
        assertTrue(repository.users().isEmpty());
    }

    @Test
    void savesAndReloadsWallet() {
        JsonWalletRepository repository = new JsonWalletRepository(dataDir, mapper);
        Wallet wallet = sampleWallet();
        repository.save(wallet);

        Wallet loaded = repository.findByOwner("alice").orElseThrow();

        assertEquals(new BigDecimal("700.00"), loaded.balance());
        assertEquals(2, loaded.categories().size());
        assertEquals(new BigDecimal("4000.00"), loaded.budget("Еда").orElseThrow().limit());
        assertEquals(new BigDecimal("300.00"), loaded.spent("Еда"));
    }

    @Test
    void throwsOnCorruptedWalletFile() throws IOException {
        Files.createDirectories(dataDir.resolve("wallets"));
        Files.writeString(dataDir.resolve("wallets").resolve("alice.json"), "{oops");

        JsonWalletRepository repository = new JsonWalletRepository(dataDir, mapper);

        assertThrows(StorageException.class, () -> repository.findByOwner("alice"));
    }

    @Test
    void exportsAndImportsSnapshot() {
        SnapshotService snapshots = new SnapshotService(mapper);
        Path file = dataDir.resolve("backup.json");

        snapshots.export(sampleWallet(), file);
        Wallet imported = snapshots.read(file);

        assertEquals("alice", imported.owner());
        assertEquals(new BigDecimal("700.00"), imported.balance());
        assertEquals(new BigDecimal("300.00"), imported.spent("Еда"));
        assertEquals(new BigDecimal("4000.00"), imported.budget("Еда").orElseThrow().limit());
    }

    @Test
    void rejectsUnknownSnapshotVersion() throws IOException {
        Path file = dataDir.resolve("old.json");
        Files.writeString(file, "{\"formatVersion\":99,\"owner\":\"alice\"}");

        assertThrows(DomainException.class, () -> new SnapshotService(mapper).read(file));
    }

    @Test
    void rejectsExportToMissingDirectory() {
        SnapshotService snapshots = new SnapshotService(mapper);
        Path file = dataDir.resolve("missing").resolve("backup.json");

        assertThrows(StorageException.class, () -> snapshots.export(new Wallet("alice"), file));
    }

    @Test
    void rejectsCorruptedSnapshot() throws IOException {
        Path file = dataDir.resolve("broken.json");
        Files.writeString(file, "not a json");

        assertThrows(DomainException.class, () -> new SnapshotService(mapper).read(file));
    }

    private Wallet sampleWallet() {
        Wallet wallet = new Wallet("alice");
        wallet.addTransaction(TransactionType.INCOME, "Зарплата",
            new BigDecimal("1000"), Fixtures.NOW, "");
        wallet.addTransaction(TransactionType.EXPENSE, "Еда",
            new BigDecimal("300"), Fixtures.NOW, "обед");
        wallet.setBudget("Еда", new BigDecimal("4000"));
        return wallet;
    }
}
