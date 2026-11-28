package ru.mephi.finance.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.Clock;
import ru.mephi.finance.cli.ConsoleApplication;
import ru.mephi.finance.core.exception.StorageException;
import ru.mephi.finance.core.service.AuthService;
import ru.mephi.finance.core.service.ReportService;
import ru.mephi.finance.core.service.WalletService;
import ru.mephi.finance.infrastructure.persistence.JsonUserRepository;
import ru.mephi.finance.infrastructure.persistence.JsonWalletRepository;
import ru.mephi.finance.infrastructure.persistence.SnapshotService;
import ru.mephi.finance.infrastructure.security.Pbkdf2PasswordHasher;

public final class Application {

    private static final String DEFAULT_DATA_DIRECTORY = "data";

    private final InputStream in;
    private final PrintStream out;

    public Application(InputStream in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public static void main(String[] args) {
        System.exit(new Application(System.in, System.out).run(args));
    }

    public int run(String[] args) {
        Path dataDirectory = Path.of(DEFAULT_DATA_DIRECTORY);
        for (int index = 0; index < args.length; index++) {
            String argument = args[index];
            if ("--help".equals(argument) || "-h".equals(argument)) {
                printUsage();
                return 0;
            }
            if ("--data".equals(argument)) {
                if (index + 1 >= args.length) {
                    out.println("Ошибка: параметр --data требует каталог");
                    printUsage();
                    return 1;
                }
                dataDirectory = Path.of(args[++index]);
                continue;
            }
            out.println("Ошибка: неизвестный параметр " + argument);
            printUsage();
            return 1;
        }
        return start(dataDirectory);
    }

    private int start(Path dataDirectory) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonUserRepository users = new JsonUserRepository(dataDirectory, mapper);
            JsonWalletRepository wallets = new JsonWalletRepository(dataDirectory, mapper);
            AuthService auth = new AuthService(users, wallets, new Pbkdf2PasswordHasher());
            WalletService walletService = new WalletService(auth, users, wallets, Clock.systemDefaultZone());
            ConsoleApplication application = new ConsoleApplication(
                in,
                out,
                auth,
                walletService,
                new ReportService(),
                new SnapshotService(mapper),
                users.warnings()
            );
            return application.run();
        } catch (StorageException exception) {
            out.println("Ошибка хранилища: " + exception.getMessage());
            return 1;
        }
    }

    private void printUsage() {
        out.println("Использование: java -jar personal-finance-cli.jar [--data <каталог>] [--help]");
        out.println("  --data <каталог>  каталог данных (по умолчанию " + DEFAULT_DATA_DIRECTORY + ")");
        out.println("  --help            показать эту справку");
    }
}
