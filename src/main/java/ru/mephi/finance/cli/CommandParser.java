package ru.mephi.finance.cli;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import ru.mephi.finance.core.exception.DomainException;

public final class CommandParser {

    public ParsedCommand parse(String line) {
        List<String> tokens = tokenize(line);
        if (tokens.isEmpty()) {
            throw new DomainException("команда не задана");
        }
        String name = tokens.get(0).toLowerCase(Locale.ROOT);
        List<String> args = new ArrayList<>();
        Map<String, String> options = new LinkedHashMap<>();
        for (int index = 1; index < tokens.size(); index++) {
            String token = tokens.get(index);
            if (token.startsWith("--")) {
                index = readOption(tokens, index, options);
            } else {
                args.add(token);
            }
        }
        return new ParsedCommand(name, List.copyOf(args), Map.copyOf(options));
    }

    private int readOption(List<String> tokens, int index, Map<String, String> options) {
        String body = tokens.get(index).substring(2);
        if (body.isEmpty()) {
            throw new DomainException("пустой параметр команды");
        }
        int equals = body.indexOf('=');
        if (equals > 0) {
            options.put(body.substring(0, equals).toLowerCase(Locale.ROOT), body.substring(equals + 1));
            return index;
        }
        String key = body.toLowerCase(Locale.ROOT);
        boolean hasValue = index + 1 < tokens.size() && !tokens.get(index + 1).startsWith("--");
        if (hasValue) {
            options.put(key, tokens.get(index + 1));
            return index + 1;
        }
        options.put(key, "");
        return index;
    }

    private List<String> tokenize(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        Character quote = null;
        boolean started = false;
        for (char character : line.toCharArray()) {
            if (quote != null) {
                if (character == quote) {
                    quote = null;
                } else {
                    current.append(character);
                }
            } else if (character == '"' || character == '\'') {
                quote = character;
                started = true;
            } else if (Character.isWhitespace(character)) {
                if (started) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    started = false;
                }
            } else {
                current.append(character);
                started = true;
            }
        }
        if (quote != null) {
            throw new DomainException("незакрытая кавычка в команде");
        }
        if (started) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}
