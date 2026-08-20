package com.example.preview;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreviewService {
    private final AccountRepository accounts;
    private final CustomerProfileRepository profiles;
    private final OrderSummaryRepository orderSummaries;
    private final AuditService auditService;

    public PreviewService(
        AccountRepository accounts,
        CustomerProfileRepository profiles,
        OrderSummaryRepository orderSummaries,
        AuditService auditService
    ) {
        this.accounts = accounts;
        this.profiles = profiles;
        this.orderSummaries = orderSummaries;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public String previewThenAudit(long accountId) {
        Account account = accounts.findById(accountId).orElseThrow();
        CustomerProfile profile = profiles.findById(accountId).orElseThrow();
        OrderSummary orderSummary = orderSummaries.findById(accountId).orElseThrow();
        account.setDisplayName("PREVIEW: " + account.getDisplayName());
        profile.setTagline("PREVIEW: " + profile.getTagline());
        orderSummary.setSummaryLabel("PREVIEW: " + orderSummary.getSummaryLabel());
        String preview = account.getDisplayName() + " [" + profile.getTagline() + "] {"
            + orderSummary.getSummaryLabel() + "} ($"
            + (account.getBalanceCents() / 100) + ".00)";
        auditService.record(account, profile, orderSummary, preview);
        return preview;
    }
}
