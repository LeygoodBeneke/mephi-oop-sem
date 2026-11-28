package ru.mephi.finance.core.exception;

public class DomainException extends RuntimeException {

    private final String usage;

    public DomainException(String message) {
        this(message, null);
    }

    public DomainException(String message, String usage) {
        super(message);
        this.usage = usage;
    }

    public String usage() {
        return usage;
    }
}
