package ru.mephi.finance.cli.commands;

import java.util.ArrayList;
import java.util.List;
import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.CommandRegistry;
import ru.mephi.finance.cli.OutputFormatter;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.exception.DomainException;

public final class HelpCommand implements Command {

    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String usage() {
        return "help [команда]";
    }

    @Override
    public String description() {
        return "Список команд или справка по одной команде";
    }

    @Override
    public String example() {
        return "help expense";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        if (command.args().size() > 1) {
            throw new DomainException("неверное число аргументов команды help", usage());
        }
        if (command.args().isEmpty()) {
            List<List<String>> rows = new ArrayList<>();
            for (Command registered : registry.all()) {
                rows.add(List.of(registered.usage(), registered.description()));
            }
            context.println(OutputFormatter.table(List.of("Команда", "Что делает"), rows));
            return;
        }
        Command target = registry.find(command.arg(0))
            .orElseThrow(() -> new DomainException("неизвестная команда: " + command.arg(0)));
        context.println(target.usage());
        context.println(target.description());
        context.println("Пример: " + target.example());
    }
}
