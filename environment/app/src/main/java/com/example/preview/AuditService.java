package com.example.preview;

import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final PreviewAuditRepository previewAudits;
    private final AccountRepository accounts;
    private final CustomerProfileRepository profiles;
    private final OrderSummaryRepository orderSummaries;

    public AuditService(
        PreviewAuditRepository previewAudits,
        AccountRepository accounts,
        CustomerProfileRepository profiles,
        OrderSummaryRepository orderSummaries
    ) {
        this.previewAudits = previewAudits;
        this.accounts = accounts;
        this.profiles = profiles;
        this.orderSummaries = orderSummaries;
    }

    public void record(
        Account account,
        CustomerProfile profile,
        OrderSummary orderSummary,
        String previewText
    ) {
        account.recordPreviewRun();
        profile.setLastAuditCode("audit-" + account.getPreviewRunCount());
        orderSummary.recordPreviewReceipt();
        previewAudits.save(new PreviewAudit(account.getId(), previewText));
        // These reads are part of the write path. FlushMode.AUTO synchronizes all
        // dirty managed state before Hibernate evaluates the SELECT statements.
        accounts.count();
        profiles.count();
        orderSummaries.count();
    }
}
