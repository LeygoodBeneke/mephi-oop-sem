package ru.mephi.finance.cli;

import java.util.List;
import java.util.Map;

public record ParsedCommand(String name, List<String> args, Map<String, String> options) {

    public String arg(int index) {
        return index < args.size() ? args.get(index) : null;
    }
}
