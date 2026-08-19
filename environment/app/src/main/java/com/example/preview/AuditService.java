package com.example.preview;

import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final PreviewAuditRepository previewAudits;
    private final AccountRepository accounts;
    private final CustomerProfileRepository profiles;

    public AuditService(
        PreviewAuditRepository previewAudits,
        AccountRepository accounts,
        CustomerProfileRepository profiles
    ) {
        this.previewAudits = previewAudits;
        this.accounts = accounts;
        this.profiles = profiles;
    }

    public void record(Account account, CustomerProfile profile, String previewText) {
        account.recordPreviewRun();
        profile.setLastAuditCode("audit-" + account.getPreviewRunCount());
        previewAudits.save(new PreviewAudit(account.getId(), previewText));
        // These reads are part of the write path. FlushMode.AUTO synchronizes all
        // dirty managed state before Hibernate evaluates the SELECT statements.
        accounts.count();
        profiles.count();
    }
}
