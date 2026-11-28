package ru.mephi.finance.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import ru.mephi.finance.cli.commands.BudgetCommand;
import ru.mephi.finance.cli.commands.CategoryCommand;
import ru.mephi.finance.cli.commands.ExitCommand;
import ru.mephi.finance.cli.commands.ExpenseCommand;
import ru.mephi.finance.cli.commands.ExportCommand;
import ru.mephi.finance.cli.commands.HelpCommand;
import ru.mephi.finance.cli.commands.HistoryCommand;
import ru.mephi.finance.cli.commands.ImportCommand;
import ru.mephi.finance.cli.commands.IncomeCommand;
import ru.mephi.finance.cli.commands.LoginCommand;
import ru.mephi.finance.cli.commands.LogoutCommand;
import ru.mephi.finance.cli.commands.RegisterCommand;
import ru.mephi.finance.cli.commands.ReportCommand;
import ru.mephi.finance.cli.commands.TransferCommand;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.exception.StorageException;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.service.AuthService;
import ru.mephi.finance.core.service.ReportService;
import ru.mephi.finance.core.service.WalletService;
import ru.mephi.finance.infrastructure.persistence.SnapshotService;

public final class ConsoleApplication {

    private final BufferedReader reader;
    private final PrintStream out;
    private final AuthService auth;
    private final CommandRegistry registry;
    private final CommandContext context;
    private final List<String> startupWarnings;

    public ConsoleApplication(
        InputStream in,
        PrintStream out,
        AuthService auth,
        WalletService wallets,
        ReportService reports,
        SnapshotService snapshots,
        List<String> startupWarnings
    ) {
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
        this.auth = auth;
        this.context = new CommandContext(auth, wallets, reports, snapshots, out);
        this.registry = buildRegistry();
        this.startupWarnings = List.copyOf(startupWarnings);
    }

    private CommandRegistry buildRegistry() {
        CommandRegistry commands = new CommandRegistry();
        commands.register(new RegisterCommand());
        commands.register(new LoginCommand());
        commands.register(new LogoutCommand());
        commands.register(new IncomeCommand());
        commands.register(new ExpenseCommand());
        commands.register(new HistoryCommand());
        commands.register(new BudgetCommand());
        commands.register(new CategoryCommand());
        commands.register(new ReportCommand());
        commands.register(new TransferCommand());
        commands.register(new ExportCommand());
        commands.register(new ImportCommand());
        commands.register(new ExitCommand());
        commands.register(new HelpCommand(commands));
        commands.registerAlias("quit", "exit");
        commands.registerAlias("?", "help");
        return commands;
    }

    public int run() {
        out.println("Личные финансы — консольное приложение. Введите help для списка команд.");
        for (String warning : startupWarnings) {
            out.println(OutputFormatter.notification(Notification.warning(warning)));
        }
        while (!context.isExitRequested()) {
            out.print(prompt());
            out.flush();
            String line;
            try {
                line = reader.readLine();
            } catch (IOException exception) {
                out.println("Ошибка чтения ввода: " + exception.getMessage());
                return 2;
            }
            if (line == null) {
                out.println();
                break;
            }
            if (line.isBlank()) {
                continue;
            }
            execute(line);
        }
        auth.saveCurrent();
        return 0;
    }

    private void execute(String line) {
        try {
            registry.execute(line, context);
        } catch (StorageException exception) {
            out.println("Ошибка хранилища: " + exception.getMessage());
        } catch (DomainException exception) {
            out.println("Ошибка: " + exception.getMessage());
            if (exception.usage() != null && !exception.usage().isBlank()) {
                out.println("Использование: " + exception.usage());
            }
        } catch (RuntimeException exception) {
            out.println("Непредвиденная ошибка: " + exception.getMessage());
        }
    }

    private String prompt() {
        String user = auth.isAuthenticated() ? auth.requireUser().login() : "guest";
        return user + "> ";
    }
}
