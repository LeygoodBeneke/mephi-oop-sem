package ru.mephi.finance.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.exception.DomainException;

class MoneyTest {

    @Test
    void parsesCommaDecimalSeparator() {
        assertEquals(new BigDecimal("1234.56"), Money.parse("1234,56"));
    }

    @Test
    void parsesSpacesAndNonBreakingSpaces() {
        assertEquals(new BigDecimal("1234.56"), Money.parse("1 234,56"));
        assertEquals(new BigDecimal("1234.56"), Money.parse("1\u00A0234,56"));
    }

    @Test
    void normalizesToTwoDecimals() {
        assertEquals(new BigDecimal("300.00"), Money.parse("300"));
    }

    @Test
    void rejectsZero() {
        assertThrows(DomainException.class, () -> Money.parse("0"));
    }

    @Test
    void rejectsNegativeAmount() {
        assertThrows(DomainException.class, () -> Money.parse("-100"));
    }

    @Test
    void rejectsNotANumber() {
        assertThrows(DomainException.class, () -> Money.parse("abc"));
    }

    @Test
    void rejectsTooLargeAmount() {
        assertThrows(DomainException.class, () -> Money.parse("1000000001"));
    }

    @Test
    void formatsWithGroupingAndComma() {
        assertEquals("63 000,00", Money.format(new BigDecimal("63000")));
        assertEquals("-500,00", Money.format(new BigDecimal("-500")));
    }

    @Test
    void formatsPercent() {
        assertEquals("82,5", Money.percent(new BigDecimal("3300"), new BigDecimal("4000")));
    }
}
