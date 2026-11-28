package ru.mephi.finance.cli.commands;

import java.util.ArrayList;
import java.util.List;
import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.OutputFormatter;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Category;
import ru.mephi.finance.core.model.TransactionType;

public final class CategoryCommand implements Command {

    @Override
    public String name() {
        return "category";
    }

    @Override
    public String usage() {
        return "category add <имя> [income|expense] | category list | "
            + "category rename <старое> <новое> | category remove <имя>";
    }

    @Override
    public String description() {
        return "Справочник категорий доходов и расходов";
    }

    @Override
    public String example() {
        return "category add Развлечения";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        if (command.args().isEmpty()) {
            throw new DomainException("укажите подкоманду: add, list, rename или remove", usage());
        }
        rejectUnknownOptions(command);
        String action = command.arg(0).toLowerCase();
        switch (action) {
            case "add" -> addCategory(command, context);
            case "list" -> listCategories(context);
            case "rename" -> renameCategory(command, context);
            case "remove" -> removeCategory(command, context);
            default -> throw new DomainException(
                "неизвестная подкоманда category: " + command.arg(0), usage());
        }
    }

    private void addCategory(ParsedCommand command, CommandContext context) {
        if (command.args().size() != 2 && command.args().size() != 3) {
            throw new DomainException("использование: category add <имя> [income|expense]", usage());
        }
        TransactionType type = command.args().size() == 3
            ? TransactionType.fromLabel(command.arg(2))
            : TransactionType.EXPENSE;
        Category category = context.wallets().addCategory(command.arg(1), type);
        context.println("Категория создана: " + category.name() + " (" + category.type().label() + ")");
    }

    private void removeCategory(ParsedCommand command, CommandContext context) {
        if (command.args().size() != 2) {
            throw new DomainException("использование: category remove <имя>", usage());
        }
        context.wallets().removeCategory(command.arg(1));
        context.println("Категория удалена: " + command.arg(1));
    }

    private void renameCategory(ParsedCommand command, CommandContext context) {
        if (command.args().size() != 3) {
            throw new DomainException("использование: category rename <старое> <новое>", usage());
        }
        context.wallets().renameCategory(command.arg(1), command.arg(2));
        context.println("Категория переименована: " + command.arg(1) + " -> " + command.arg(2));
    }

    private void listCategories(CommandContext context) {
        if (context.auth().requireWallet().categories().isEmpty()) {
            context.println("Категорий пока нет.");
            return;
        }
        List<List<String>> rows = new ArrayList<>();
        for (Category category : context.auth().requireWallet().categories()) {
            rows.add(List.of(category.name(), category.type().label()));
        }
        context.println(OutputFormatter.table(List.of("Категория", "Тип"), rows));
    }
}
