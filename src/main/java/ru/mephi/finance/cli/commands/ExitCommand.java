package ru.mephi.finance.cli.commands;

import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.ParsedCommand;

public final class ExitCommand implements Command {

    @Override
    public String name() {
        return "exit";
    }

    @Override
    public String usage() {
        return "exit";
    }

    @Override
    public String description() {
        return "Сохранить данные и выйти (quit)";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 0);
        context.auth().saveCurrent();
        context.println("Данные сохранены. До свидания.");
        context.requestExit();
    }
}
