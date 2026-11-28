package ru.mephi.finance.cli.commands;

import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.service.OperationResult;

public final class ExpenseCommand implements Command {

    @Override
    public String name() {
        return "expense";
    }

    @Override
    public String usage() {
        return "expense <категория> <сумма>";
    }

    @Override
    public String description() {
        return "Добавить расход";
    }

    @Override
    public String example() {
        return "expense Еда 300";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        requireArgs(command, 2);
        rejectUnknownOptions(command);
        OperationResult result = context.wallets().addExpense(command.arg(0), Money.parse(command.arg(1)));
        printOperation(context, result, "Расход добавлен");
    }
}
