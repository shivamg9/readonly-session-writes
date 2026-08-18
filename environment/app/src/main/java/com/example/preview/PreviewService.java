package com.example.preview;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreviewService {
    private final AccountRepository accounts;
    private final AuditService auditService;

    public PreviewService(AccountRepository accounts, AuditService auditService) {
        this.accounts = accounts;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public String previewThenAudit(long accountId) {
        Account account = accounts.findById(accountId).orElseThrow();
        account.setDisplayName("PREVIEW: " + account.getDisplayName());
        String preview = account.getDisplayName() + " ($" + (account.getBalanceCents() / 100) + ".00)";
        auditService.record(accountId, preview);
        return preview;
    }
}
