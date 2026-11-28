package ru.mephi.finance.cli.commands;

import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.service.OperationResult;

public final class IncomeCommand implements Command {

    @Override
    public String name() {
        return "income";
    }

    @Override
    public String usage() {
        return "income <категория> <сумма>";
    }

    @Override
    public String description() {
        return "Добавить доход";
    }

    @Override
    public String example() {
        return "income Зарплата 20000";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 2);
        rejectUnknownOptions(command);
        OperationResult result = context.wallets().addIncome(command.arg(0), Money.parse(command.arg(1)));
        printOperation(context, result, "Доход добавлен");
    }
}
