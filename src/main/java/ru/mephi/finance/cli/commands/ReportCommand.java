package ru.mephi.finance.cli.commands;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.OutputFormatter;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.model.Period;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.core.service.Report;
import ru.mephi.finance.core.service.Report.BudgetStatus;
import ru.mephi.finance.core.service.Report.CategoryTotal;
import ru.mephi.finance.core.validation.Validation;

public final class ReportCommand implements Command {

    @Override
    public String name() {
        return "report";
    }

    @Override
    public String usage() {
        return "report [категория...] [--from YYYY-MM-DD] [--to YYYY-MM-DD]";
    }

    @Override
    public String description() {
        return "Сводка: доходы, расходы, категории и остатки бюджетов";
    }

    @Override
    public String example() {
        return "report Еда Такси --from 2026-11-01 --to 2026-11-30";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        rejectUnknownOptions(command, "from", "to");
        Wallet wallet = context.auth().requireWallet();
        Report report = context.reports().report(wallet, command.args(), period(command.options()));
        context.println("Доходы: " + Money.format(report.income()));
        context.println("Расходы: " + Money.format(report.expense()));
        context.println("Баланс: " + Money.format(report.balance()));
        printCategories(context, wallet, "Доходы по категориям:", report.incomeCategories());
        printCategories(context, wallet, "Расходы по категориям:", report.expenseCategories());
        printBudgets(context, report.budgets());
        for (Notification notification : report.notifications()) {
            context.println(OutputFormatter.notification(notification));
        }
    }

    private Period period(Map<String, String> options) {
        LocalDate from = options.containsKey("from") ? Validation.date(options.get("from")) : null;
        LocalDate to = options.containsKey("to") ? Validation.date(options.get("to")) : null;
        return new Period(from, to);
    }

    private void printCategories(
        CommandContext context,
        Wallet wallet,
        String title,
        List<CategoryTotal> categories
    ) {
        if (categories.isEmpty()) {
            return;
        }
        List<List<String>> rows = new ArrayList<>();
        for (CategoryTotal total : categories) {
            String name = total.category();
            if (wallet.budget(name).isEmpty() && wallet.category(name)
                .filter(category -> category.type() == TransactionType.EXPENSE)
                .isPresent()) {
                name = name + " (бюджет не задан)";
            }
            rows.add(List.of(name, Money.format(total.amount())));
        }
        context.println("");
        context.println(title);
        context.println(OutputFormatter.table(List.of("Категория", "Сумма"), rows, 1));
    }

    private void printBudgets(CommandContext context, List<BudgetStatus> budgets) {
        if (budgets.isEmpty()) {
            return;
        }
        List<List<String>> rows = new ArrayList<>();
        for (BudgetStatus budget : budgets) {
            rows.add(List.of(
                budget.category(),
                Money.format(budget.limit()),
                Money.format(budget.spent()),
                Money.format(budget.remaining())
            ));
        }
        context.println("");
        context.println("Бюджеты:");
        context.println(OutputFormatter.table(
            List.of("Категория", "Лимит", "Потрачено", "Остаток"), rows, 1, 2, 3));
    }
}
