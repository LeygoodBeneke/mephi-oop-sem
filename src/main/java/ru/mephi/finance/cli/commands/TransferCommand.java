package ru.mephi.finance.cli.commands;

import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.OutputFormatter;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.service.OperationResult;

public final class TransferCommand implements Command {

    @Override
    public String name() {
        return "transfer";
    }

    @Override
    public String usage() {
        return "transfer <login> <сумма>";
    }

    @Override
    public String description() {
        return "Перевести деньги другому пользователю";
    }

    @Override
    public String example() {
        return "transfer bob 2000";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 2);
        rejectUnknownOptions(command);
        OperationResult result = context.wallets().transfer(command.arg(0), Money.parse(command.arg(1)));
        context.println("Перевод выполнен: " + command.arg(0) + " "
            + Money.format(result.transaction().amount()));
        context.println("Баланс: " + Money.format(result.balance()));
        for (Notification notification : result.notifications()) {
            context.println(OutputFormatter.notification(notification));
        }
    }
}
