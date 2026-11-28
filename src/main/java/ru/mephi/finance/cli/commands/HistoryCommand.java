package ru.mephi.finance.cli.commands;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import ru.mephi.finance.cli.Command;
import ru.mephi.finance.cli.CommandContext;
import ru.mephi.finance.cli.OutputFormatter;
import ru.mephi.finance.cli.ParsedCommand;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Transaction;

public final class HistoryCommand implements Command {

    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 1000;

    @Override
    public String name() {
        return "history";
    }

    @Override
    public String usage() {
        return "history [N]";
    }

    @Override
    public String description() {
        return "Последние N операций (по умолчанию 10)";
    }

    @Override
    public String example() {
        return "history 5";
    }

    @Override
    public void execute(ParsedCommand command, CommandContext context) {
        if (command.args().size() > 1) {
            throw new DomainException("неверное число аргументов команды history", usage());
        }
        rejectUnknownOptions(command);
        int limit = command.args().isEmpty() ? DEFAULT_LIMIT : parseLimit(command.arg(0));
        List<Transaction> history = context.wallets().history(limit);
        if (history.isEmpty()) {
            context.println("Операций пока нет.");
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            .withZone(ZoneId.systemDefault());
        List<List<String>> rows = new ArrayList<>();
        for (Transaction transaction : history) {
            rows.add(List.of(
                formatter.format(transaction.timestamp()),
                transaction.type().label(),
                transaction.category(),
                Money.format(transaction.amount()),
                transaction.note()
            ));
        }
        context.println(OutputFormatter.table(
            List.of("Дата", "Тип", "Категория", "Сумма", "Заметка"), rows, 3));
    }

    private int parseLimit(String raw) {
        try {
            int limit = Integer.parseInt(raw);
            if (limit <= 0 || limit > MAX_LIMIT) {
                throw new DomainException("N должно быть от 1 до " + MAX_LIMIT);
            }
            return limit;
        } catch (NumberFormatException exception) {
            throw new DomainException("N должно быть целым числом: " + raw, usage());
        }
    }
}
