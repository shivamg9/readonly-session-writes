package com.example.preview;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreviewService {
    private final AccountRepository accounts;
    private final CustomerProfileRepository profiles;
    private final AuditService auditService;

    public PreviewService(
        AccountRepository accounts,
        CustomerProfileRepository profiles,
        AuditService auditService
    ) {
        this.accounts = accounts;
        this.profiles = profiles;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public String previewThenAudit(long accountId) {
        Account account = accounts.findById(accountId).orElseThrow();
        CustomerProfile profile = profiles.findById(accountId).orElseThrow();
        account.setDisplayName("PREVIEW: " + account.getDisplayName());
        profile.setTagline("PREVIEW: " + profile.getTagline());
        String preview = account.getDisplayName() + " [" + profile.getTagline() + "] ($"
            + (account.getBalanceCents() / 100) + ".00)";
        auditService.record(account, profile, preview);
        return preview;
    }
}
