package ru.mephi.finance.cli.commands;

import java.nio.file.Path;
import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Wallet;

public final class ImportCommand implements Command {

    @Override
    public String name() {
        return "import";
    }

    @Override
    public String usage() {
        return "import <файл.json>";
    }

    @Override
    public String description() {
        return "Заменить кошелёк данными из JSON-снимка";
    }

    @Override
    public String example() {
        return "import backup.json";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 1);
        rejectUnknownOptions(command);
        Wallet imported = context.snapshots().read(Path.of(command.arg(0)));
        context.wallets().replaceCurrentWallet(imported);
        Wallet current = context.auth().requireWallet();
        context.println("Импортировано операций: " + current.transactions().size()
            + ", баланс: " + Money.format(current.balance()));
    }
}
