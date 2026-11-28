package ru.mephi.finance.cli;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ru.mephi.finance.core.model.Notification;

public final class OutputFormatter {

    private OutputFormatter() {
    }

    public static String notification(Notification notification) {
        return "[" + notification.level() + "] " + notification.message();
    }

    public static String table(List<String> headers, List<List<String>> rows, int... rightAligned) {
        int[] widths = new int[headers.size()];
        for (int index = 0; index < headers.size(); index++) {
            widths[index] = headers.get(index).length();
        }
        for (List<String> row : rows) {
            for (int index = 0; index < headers.size(); index++) {
                widths[index] = Math.max(widths[index], cell(row, index).length());
            }
        }
        Set<Integer> rightColumns = new HashSet<>();
        Arrays.stream(rightAligned).forEach(rightColumns::add);
        StringBuilder builder = new StringBuilder();
        appendRow(builder, headers, widths, Set.of());
        appendSeparator(builder, widths);
        for (List<String> row : rows) {
            appendRow(builder, row, widths, rightColumns);
        }
        return builder.toString();
    }

    private static void appendRow(
        StringBuilder builder,
        List<String> row,
        int[] widths,
        Set<Integer> rightColumns
    ) {
        List<String> cells = new ArrayList<>();
        for (int index = 0; index < widths.length; index++) {
            cells.add(pad(cell(row, index), widths[index], rightColumns.contains(index)));
        }
        builder.append(String.join("  ", cells).stripTrailing()).append(System.lineSeparator());
    }

    private static void appendSeparator(StringBuilder builder, int[] widths) {
        int total = 0;
        for (int width : widths) {
            total += width;
        }
        total += 2 * (widths.length - 1);
        builder.append("-".repeat(Math.max(0, total))).append(System.lineSeparator());
    }

    private static String cell(List<String> row, int index) {
        if (index >= row.size() || row.get(index) == null) {
            return "";
        }
        return row.get(index);
    }

    private static String pad(String value, int width, boolean right) {
        int spaces = Math.max(0, width - value.length());
        String padding = " ".repeat(spaces);
        return right ? padding + value : value + padding;
    }
}
