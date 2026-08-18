package com.example.preview;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScenarioService {
    private final PreviewService previewService;
    private final AccountRepository accounts;
    private final PreviewAuditRepository previewAudits;

    public ScenarioService(PreviewService previewService, AccountRepository accounts, PreviewAuditRepository previewAudits) {
        this.previewService = previewService;
        this.accounts = accounts;
        this.previewAudits = previewAudits;
    }

    @Transactional
    public String run() {
        String preview = previewService.previewThenAudit(1L);
        List<Account> finalAccounts = accounts.findAllById(List.of(1L, 2L, 3L));
        String state = finalAccounts.stream()
            .map(a -> a.getId() + ":" + a.getDisplayName() + ":" + a.getBalanceCents())
            .sorted()
            .reduce((left, right) -> left + "," + right)
            .orElseThrow();
        return "preview=" + preview + "\naudit_count=" + previewAudits.count() + "\naccounts=" + state;
    }
}
