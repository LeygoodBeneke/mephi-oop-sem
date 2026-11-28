package ru.mephi.finance.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationTest {

    @TempDir
    Path dataDir;

    @Test
    void reproducesTaskScenario() {
        String output = run("""
            register alice secret123
            login alice secret123
            expense Еда 300
            expense Еда 500
            expense Развлечения 3000
            expense "Коммунальные услуги" 3000
            expense Такси 1500
            income Зарплата 20000
            income Зарплата 40000
            income Бонус 3000
            budget set Еда 4000
            budget set Развлечения 3000
            budget set "Коммунальные услуги" 2500
            report
            exit
            """);

        assertTrue(output.contains("Доходы: 63 000,00"));
        assertTrue(output.contains("Расходы: 8 300,00"));
        assertTrue(output.contains("3 200,00"));
        assertTrue(output.contains("-500,00"));
    }

    @Test
    void listsCommandsInHelp() {
        String output = run("help\nexit\n");

        assertTrue(output.contains("register <login> <password>"));
        assertTrue(output.contains("report"));
        assertTrue(output.contains("transfer"));
    }

    @Test
    void showsHelpForSingleCommand() {
        String output = run("help expense\nexit\n");

        assertTrue(output.contains("expense <категория> <сумма>"));
        assertTrue(output.contains("Пример: expense Еда 300"));
    }

    @Test
    void unknownCommandDoesNotStopLoop() {
        String output = run("foo bar\nexit\n");

        assertTrue(output.contains("неизвестная команда: foo"));
        assertTrue(output.contains("До свидания"));
    }

    @Test
    void requiresAuthenticationForFinanceCommands() {
        String output = run("expense Еда 100\nexit\n");

        assertTrue(output.contains("сначала войдите или зарегистрируйтесь"));
    }

    @Test
    void reportsInvalidAmountWithoutCrash() {
        String output = run("register alice secret123\nlogin alice secret123\nexpense Еда abc\nexit\n");

        assertTrue(output.contains("сумма должна быть числом"));
        assertTrue(output.contains("До свидания"));
    }

    @Test
    void keepsDataBetweenRuns() {
        run("register alice secret123\nlogin alice secret123\nincome Зарплата 1000\nexit\n");

        String output = run("login alice secret123\nreport\nexit\n");

        assertTrue(output.contains("Доходы: 1 000,00"));
        assertTrue(output.contains("Вы вошли как alice"));
    }

    @Test
    void transfersBetweenUsersThroughCli() {
        String output = run("""
            register alice secret123
            register bob secret123
            login alice secret123
            income Зарплата 1000
            transfer bob 200
            logout
            login bob secret123
            report
            exit
            """);

        assertTrue(output.contains("Перевод выполнен"));
        assertTrue(output.contains("Доходы: 200,00"));
        assertTrue(output.contains("Перевод от alice"));
    }

    @Test
    void finishesOnEndOfInput() {
        String output = run("register alice secret123\n");

        assertTrue(output.contains("Пользователь alice зарегистрирован"));
    }

    @Test
    void rejectsUnknownStartupOption() {
        int code = new Application(
            new ByteArrayInputStream(new byte[0]),
            new PrintStream(OutputStream.nullOutputStream(), true, StandardCharsets.UTF_8)
        ).run(new String[] {"--unknown"});

        assertEquals(1, code);
    }

    @Test
    void printsUsageForHelpFlag() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int code = new Application(
            new ByteArrayInputStream(new byte[0]),
            new PrintStream(buffer, true, StandardCharsets.UTF_8)
        ).run(new String[] {"--help"});

        assertEquals(0, code);
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("--data"));
    }

    private String run(String script) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int code = new Application(
            new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)),
            new PrintStream(buffer, true, StandardCharsets.UTF_8)
        ).run(new String[] {"--data", dataDir.toString()});
        assertEquals(0, code);
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
