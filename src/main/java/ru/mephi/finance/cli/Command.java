package ru.mephi.finance.cli;

import java.util.List;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.service.OperationResult;

public interface Command {

    String name();

    String usage();

    String description();

    default String example() {
        return usage();
    }

    void execute(ParsedCommand command, CommandContext context);

    default void requireArgs(ParsedCommand command, int expected) {
        if (command.args().size() != expected) {
            throw new DomainException("неверное число аргументов команды " + name(), usage());
        }
    }

    default void rejectUnknownOptions(ParsedCommand command, String... allowed) {
        List<String> permitted = List.of(allowed);
        for (String option : command.options().keySet()) {
            if (!permitted.contains(option)) {
                throw new DomainException("неизвестный параметр --" + option, usage());
            }
        }
    }

    default void printOperation(CommandContext context, OperationResult result, String action) {
        context.println(action + ": " + result.transaction().category()
            + " " + Money.format(result.transaction().amount()));
        context.println("Баланс: " + Money.format(result.balance()));
        for (Notification notification : result.notifications()) {
            context.println(OutputFormatter.notification(notification));
        }
    }
}
