package ru.mephi.finance.cli.commands;

import java.nio.file.Path;
import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.model.Wallet;

public final class ExportCommand implements Command {

    @Override
    public String name() {
        return "export";
    }

    @Override
    public String usage() {
        return "export <файл.json>";
    }

    @Override
    public String description() {
        return "Экспортировать кошелёк в JSON-снимок";
    }

    @Override
    public String example() {
        return "export backup.json";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 1);
        rejectUnknownOptions(command);
        Wallet wallet = context.auth().requireWallet();
        Path file = Path.of(command.arg(0));
        context.snapshots().export(wallet, file);
        context.println("Экспортировано операций: " + wallet.transactions().size()
            + " в файл " + file);
    }
}
