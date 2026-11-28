package ru.mephi.finance.cli;

import java.io.PrintStream;
import ru.mephi.finance.core.service.AuthService;
import ru.mephi.finance.core.service.ReportService;
import ru.mephi.finance.core.service.WalletService;
import ru.mephi.finance.infrastructure.persistence.SnapshotService;

public final class CommandContext {

    private final AuthService auth;
    private final WalletService wallets;
    private final ReportService reports;
    private final SnapshotService snapshots;
    private final PrintStream out;
    private boolean exitRequested;

    public CommandContext(
        AuthService auth,
        WalletService wallets,
        ReportService reports,
        SnapshotService snapshots,
        PrintStream out
    ) {
        this.auth = auth;
        this.wallets = wallets;
        this.reports = reports;
        this.snapshots = snapshots;
        this.out = out;
    }

    public AuthService auth() {
        return auth;
    }

    public WalletService wallets() {
        return wallets;
    }

    public ReportService reports() {
        return reports;
    }

    public SnapshotService snapshots() {
        return snapshots;
    }

    public void println(String text) {
        out.println(text);
    }

    public void requestExit() {
        exitRequested = true;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }
}
