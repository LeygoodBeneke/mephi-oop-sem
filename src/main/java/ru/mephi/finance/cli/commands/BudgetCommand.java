package ru.mephi.finance.cli.commands;

import java.util.ArrayList;
import java.util.List;
import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.OutputFormatter;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.service.Report.BudgetStatus;

public final class BudgetCommand implements Command {

    @Override
    public String name() {
        return "budget";
    }

    @Override
    public String usage() {
        return "budget set <категория> <лимит> | budget list | budget remove <категория>";
    }

    @Override
    public String description() {
        return "Бюджеты по категориям расходов";
    }

    @Override
    public String example() {
        return "budget set Еда 4000";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        if (command.args().isEmpty()) {
            throw new DomainException("укажите подкоманду: set, list или remove", usage());
        }
        rejectUnknownOptions(command);
        String action = command.arg(0).toLowerCase();
        switch (action) {
            case "set" -> setBudget(command, context);
            case "list" -> listBudgets(context);
            case "remove" -> removeBudget(command, context);
            default -> throw new DomainException("неизвестная подкоманда budget: " + command.arg(0), usage());
        }
    }

    private void setBudget(ParsedCommand command, CommandContext context) {
        if (command.args().size() != 3) {
            throw new DomainException("использование: budget set <категория> <лимит>", usage());
        }
        context.wallets().setBudget(command.arg(1), Money.parse(command.arg(2)));
        context.println("Бюджет установлен: " + command.arg(1) + " " + Money.format(Money.parse(command.arg(2))));
    }

    private void removeBudget(ParsedCommand command, CommandContext context) {
        if (command.args().size() != 2) {
            throw new DomainException("использование: budget remove <категория>", usage());
        }
        context.wallets().removeBudget(command.arg(1));
        context.println("Бюджет удалён: " + command.arg(1));
    }

    private void listBudgets(CommandContext context) {
        if (context.auth().requireWallet().budgets().isEmpty()) {
            context.println("Бюджеты не заданы.");
            return;
        }
        List<BudgetStatus> statuses = context.reports().budgetStatuses(context.auth().requireWallet());
        List<List<String>> rows = new ArrayList<>();
        for (BudgetStatus status : statuses) {
            rows.add(List.of(
                status.category(),
                Money.format(status.limit()),
                Money.format(status.spent()),
                Money.format(status.remaining())
            ));
        }
        context.println(OutputFormatter.table(
            List.of("Категория", "Лимит", "Потрачено", "Остаток"), rows, 1, 2, 3));
    }
}
