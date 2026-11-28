package ru.mephi.finance.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.exception.DomainException;

class CommandParserTest {

    private final CommandParser parser = new CommandParser();

    @Test
    void parsesCommandAndArguments() {
        ParsedCommand command = parser.parse("expense Еда 300");

        assertEquals("expense", command.name());
        assertEquals(List.of("Еда", "300"), command.args());
        assertEquals(Map.of(), command.options());
    }

    @Test
    void lowercasesCommandName() {
        assertEquals("login", parser.parse("LOGIN alice secret123").name());
    }

    @Test
    void keepsQuotedArgumentsWithSpaces() {
        ParsedCommand command = parser.parse("expense \"Коммунальные услуги\" 3000");

        assertEquals(List.of("Коммунальные услуги", "3000"), command.args());
    }

    @Test
    void parsesOptionWithSeparateValue() {
        ParsedCommand command = parser.parse("report --from 2026-11-01 --to 2026-11-30");

        assertEquals("2026-11-01", command.options().get("from"));
        assertEquals("2026-11-30", command.options().get("to"));
    }

    @Test
    void parsesOptionWithEquals() {
        ParsedCommand command = parser.parse("report Еда --from=2026-11-01");

        assertEquals("2026-11-01", command.options().get("from"));
        assertEquals(List.of("Еда"), command.args());
    }

    @Test
    void rejectsUnclosedQuote() {
        assertThrows(DomainException.class, () -> parser.parse("expense \"Еда 300"));
    }

    @Test
    void rejectsEmptyCommand() {
        assertThrows(DomainException.class, () -> parser.parse("   "));
    }
}
