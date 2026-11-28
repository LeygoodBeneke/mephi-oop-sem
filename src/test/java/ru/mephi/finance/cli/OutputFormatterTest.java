package ru.mephi.finance.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.model.Notification;

class OutputFormatterTest {

    @Test
    void buildsAlignedTable() {
        String table = OutputFormatter.table(
            List.of("Категория", "Сумма"),
            List.of(List.of("Еда", "800,00"), List.of("Коммунальные услуги", "3 000,00")),
            1
        );

        String[] lines = table.split(System.lineSeparator());
        assertEquals(4, lines.length);
        assertTrue(lines[0].startsWith("Категория"));
        assertTrue(lines[1].startsWith("-----"));
        assertTrue(lines[2].contains("Еда"));
        assertTrue(lines[2].endsWith("800,00"));
        assertTrue(lines[3].endsWith("3 000,00"));
    }

    @Test
    void formatsNotificationWithLevel() {
        assertEquals("[WARNING] баланс отрицательный",
            OutputFormatter.notification(Notification.warning("баланс отрицательный")));
    }
}
