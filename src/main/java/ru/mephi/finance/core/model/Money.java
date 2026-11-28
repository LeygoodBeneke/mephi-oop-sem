package ru.mephi.finance.core.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import ru.mephi.finance.core.exception.DomainException;

public final class Money {

    public static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000000");
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private Money() {
    }

    public static BigDecimal parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new DomainException("сумма не может быть пустой");
        }
        String cleaned = raw.replaceAll("[\\s\\u00A0\\u202F]", "").replace(',', '.');
        if (cleaned.isEmpty()) {
            throw new DomainException("сумма не может быть пустой");
        }
        BigDecimal value;
        try {
            value = new BigDecimal(cleaned);
        } catch (NumberFormatException exception) {
            throw new DomainException("сумма должна быть числом: " + raw);
        }
        if (value.signum() <= 0) {
            throw new DomainException("сумма должна быть больше нуля: " + raw);
        }
        if (value.compareTo(MAX_AMOUNT) > 0) {
            throw new DomainException("сумма не может превышать 1 000 000 000: " + raw);
        }
        return normalize(value);
    }

    public static BigDecimal normalize(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static String format(BigDecimal value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator(' ');
        symbols.setDecimalSeparator(',');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        return format.format(normalize(value));
    }

    public static String percent(BigDecimal part, BigDecimal total) {
        BigDecimal value = part.multiply(BigDecimal.valueOf(100))
            .divide(total, 1, RoundingMode.HALF_UP);
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setDecimalSeparator(',');
        DecimalFormat format = new DecimalFormat("#0.#", symbols);
        return format.format(value);
    }
}
