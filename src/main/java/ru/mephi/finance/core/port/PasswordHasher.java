package ru.mephi.finance.core.port;

public interface PasswordHasher {

    String newSalt();

    String hash(String password, String salt);

    boolean matches(String password, String salt, String passwordHash);
}
