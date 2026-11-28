package ru.mephi.finance.cli.commands;

import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.ParsedCommand;

public final class LogoutCommand implements Command {

    @Override
    public String name() {
        return "logout";
    }

    @Override
    public String usage() {
        return "logout";
    }

    @Override
    public String description() {
        return "Сохранить кошелёк и закрыть сессию";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 0);
        context.auth().requireUser();
        context.auth().logout();
        context.println("Сессия закрыта, данные сохранены.");
    }
}
