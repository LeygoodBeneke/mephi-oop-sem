package ru.mephi.finance.core.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import ru.mephi.finance.core.exception.DomainException;

public record Period(LocalDate from, LocalDate to) {

    public Period {
        if (from != null && to != null && from.isAfter(to)) {
            throw new DomainException("начало периода позже конца: " + from + " > " + to);
        }
    }

    public static Period all() {
        return new Period(null, null);
    }

    public boolean contains(Instant instant) {
        LocalDate date = LocalDate.ofInstant(instant, ZoneId.systemDefault());
        boolean afterStart = from == null || !date.isBefore(from);
        boolean beforeEnd = to == null || !date.isAfter(to);
        return afterStart && beforeEnd;
    }
}
