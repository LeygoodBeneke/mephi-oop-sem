package ru.mephi.finance.cli.commands;

import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.OutputFormatter;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.service.LoginResult;

public final class LoginCommand implements Command {

    @Override
    public String name() {
        return "login";
    }

    @Override
    public String usage() {
        return "login <login> <password>";
    }

    @Override
    public String description() {
        return "Войти и загрузить свой кошелёк";
    }

    @Override
    public String example() {
        return "login alice secret123";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 2);
        LoginResult result = context.auth().login(command.arg(0), command.arg(1));
        context.println("Вы вошли как " + result.user().login());
        context.println("Баланс: " + Money.format(result.wallet().balance())
            + ", операций: " + result.wallet().transactions().size());
        for (String warning : result.warnings()) {
            context.println(OutputFormatter.notification(Notification.warning(warning)));
        }
    }
}
