package ru.mephi.finance.cli.commands;

import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.model.User;

public final class RegisterCommand implements Command {

    @Override
    public String name() {
        return "register";
    }

    @Override
    public String usage() {
        return "register <login> <password>";
    }

    @Override
    public String description() {
        return "Создать нового пользователя";
    }

    @Override
    public String example() {
        return "register alice secret123";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 2);
        User user = context.auth().register(command.arg(0), command.arg(1));
        context.println("Пользователь " + user.login() + " зарегистрирован. Войдите: login "
            + user.login() + " <пароль>");
    }
}
