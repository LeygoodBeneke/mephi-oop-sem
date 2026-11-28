package ru.mephi.finance.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import ru.mephi.finance.core.exception.DomainException;
import ru.mephi.finance.core.model.Money;
import ru.mephi.finance.core.model.Transaction;
import ru.mephi.finance.core.model.TransactionType;
import ru.mephi.finance.core.model.Wallet;
import ru.mephi.finance.infrastructure.persistence.dto.WalletFileDto;
import ru.mephi.finance.infrastructure.persistence.dto.WalletFileDto.BudgetDto;
import ru.mephi.finance.infrastructure.persistence.dto.WalletFileDto.CategoryDto;
import ru.mephi.finance.infrastructure.persistence.dto.WalletFileDto.TransactionDto;

public final class WalletMapper {

    private WalletMapper() {
    }

    public static WalletFileDto toDto(Wallet wallet) {
        List<CategoryDto> categories = wallet.categories().stream()
            .map(category -> new CategoryDto(category.name(), category.type().name()))
            .toList();
        List<TransactionDto> transactions = wallet.transactions().stream()
            .map(WalletMapper::transactionDto)
            .toList();
        List<BudgetDto> budgets = wallet.budgets().stream()
            .map(budget -> new BudgetDto(budget.category(), budget.limit().toPlainString()))
            .toList();
        return new WalletFileDto(
            WalletFileDto.CURRENT_VERSION,
            wallet.owner(),
            categories,
            transactions,
            budgets
        );
    }

    public static Wallet toModel(WalletFileDto dto) {
        if (dto.owner() == null || dto.owner().isBlank()) {
            throw new DomainException("в файле не указан владелец кошелька");
        }
        Wallet wallet = new Wallet(dto.owner());
        for (CategoryDto category : emptyIfNull(dto.categories())) {
            wallet.addCategory(category.name(), TransactionType.fromLabel(category.type()));
        }
        for (TransactionDto transaction : emptyIfNull(dto.transactions())) {
            wallet.addTransaction(
                TransactionType.fromLabel(transaction.type()),
                transaction.category(),
                Money.parse(transaction.amount()),
                Instant.parse(transaction.timestamp()),
                transaction.note()
            );
        }
        for (BudgetDto budget : emptyIfNull(dto.budgets())) {
            wallet.setBudget(budget.category(), Money.parse(budget.amount()));
        }
        return wallet;
    }

    private static TransactionDto transactionDto(Transaction transaction) {
        return new TransactionDto(
            transaction.id().toString(),
            transaction.type().name(),
            transaction.category(),
            transaction.amount().toPlainString(),
            transaction.timestamp().toString(),
            transaction.note()
        );
    }

    private static <T> List<T> emptyIfNull(List<T> values) {
        return values == null ? List.of() : values;
    }
}
