package com.example.preview;

import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final PreviewAuditRepository previewAudits;
    private final AccountRepository accounts;

    public AuditService(PreviewAuditRepository previewAudits, AccountRepository accounts) {
        this.previewAudits = previewAudits;
        this.accounts = accounts;
    }

    public void record(Long accountId, String previewText) {
        previewAudits.save(new PreviewAudit(accountId, previewText));
        // This query is deliberately part of the write path. With FlushMode.AUTO it
        // synchronizes any dirty managed Account before Hibernate runs the SELECT.
        accounts.count();
    }
}
