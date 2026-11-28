package ru.mephi.finance.core.service;

import java.math.BigDecimal;
import java.util.List;
import ru.mephi.finance.core.model.Notification;
import ru.mephi.finance.core.model.Transaction;

public record OperationResult(Transaction transaction, List<Notification> notifications, BigDecimal balance) {
}
