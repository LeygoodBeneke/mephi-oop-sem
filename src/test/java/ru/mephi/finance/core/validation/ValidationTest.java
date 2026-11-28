package ru.mephi.finance.core.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import ru.mephi.finance.core.exception.DomainException;

class ValidationTest {

    @Test
    void acceptsValidLogin() {
        assertEquals("alice", Validation.login(" alice "));
    }

    @Test
    void rejectsShortLogin() {
        assertThrows(DomainException.class, () -> Validation.login("ab"));
    }

    @Test
    void rejectsInvalidLoginCharacters() {
        assertThrows(DomainException.class, () -> Validation.login("alice smith"));
    }

    @Test
    void rejectsShortPassword() {
        assertThrows(DomainException.class, () -> Validation.password("12345"));
    }

    @Test
    void rejectsBlankCategoryName() {
        assertThrows(DomainException.class, () -> Validation.categoryName("   "));
    }

    @Test
    void parsesIsoDate() {
        assertEquals(LocalDate.of(2026, 11, 30), Validation.date("2026-11-30"));
    }

    @Test
    void rejectsWrongDateFormat() {
        assertThrows(DomainException.class, () -> Validation.date("30.11.2026"));
    }

    @Test
    void rejectsEmptyDate() {
        assertThrows(DomainException.class, () -> Validation.date(""));
    }
}
