package ru.mephi.finance.cli;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import ru.mephi.finance.core.exception.DomainException;

public final class CommandRegistry {

    private final Map<String, Command> commands = new LinkedHashMap<>();
    private final Map<String, String> aliases = new LinkedHashMap<>();
    private final CommandParser parser = new CommandParser();

    public void register(Command command) {
        commands.put(command.name().toLowerCase(Locale.ROOT), command);
    }

    public void registerAlias(String alias, String target) {
        aliases.put(alias.toLowerCase(Locale.ROOT), target.toLowerCase(Locale.ROOT));
    }

    public List<Command> all() {
        return List.copyOf(commands.values());
    }

    public Optional<Command> find(String name) {
        if (name == null) {
            return Optional.empty();
        }
        String key = name.toLowerCase(Locale.ROOT);
        String target = aliases.getOrDefault(key, key);
        return Optional.ofNullable(commands.get(target));
    }

    public void execute(String line, CommandContext context) {
        ParsedCommand parsed = parser.parse(line);
        Command command = find(parsed.name())
            .orElseThrow(() -> new DomainException(
                "неизвестная команда: " + parsed.name() + ". Введите help"));
        command.execute(parsed, context);
    }
}
