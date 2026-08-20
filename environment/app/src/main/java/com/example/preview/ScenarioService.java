package com.example.preview;

import java.util.List;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScenarioService {
    private final PreviewService previewService;
    private final AccountRepository accounts;
    private final CustomerProfileRepository profiles;
    private final OrderSummaryRepository orderSummaries;
    private final PreviewAuditRepository previewAudits;
    private final EntityManager entityManager;

    public ScenarioService(
        PreviewService previewService,
        AccountRepository accounts,
        CustomerProfileRepository profiles,
        OrderSummaryRepository orderSummaries,
        PreviewAuditRepository previewAudits,
        EntityManager entityManager
    ) {
        this.previewService = previewService;
        this.accounts = accounts;
        this.profiles = profiles;
        this.orderSummaries = orderSummaries;
        this.previewAudits = previewAudits;
        this.entityManager = entityManager;
    }

    @Transactional
    public String run() {
        String preview = previewService.previewThenAudit(1L);
        List<Account> finalAccounts = accounts.findAllById(List.of(1L, 2L, 3L));
        List<CustomerProfile> finalProfiles = profiles.findAllById(List.of(1L, 2L, 3L));
        List<OrderSummary> finalOrderSummaries = orderSummaries.findAllById(List.of(1L, 2L, 3L));
        String state = finalAccounts.stream()
            .map(a -> a.getId() + ":" + a.getDisplayName() + ":" + a.getBalanceCents() + ":" + a.getPreviewRunCount())
            .sorted()
            .reduce((left, right) -> left + "," + right)
            .orElseThrow();
        String profileState = finalProfiles.stream()
            .map(p -> p.getId() + ":" + p.getTagline() + ":" + p.getLastAuditCode())
            .sorted()
            .reduce((left, right) -> left + "," + right)
            .orElseThrow();
        String orderSummaryState = finalOrderSummaries.stream()
            .map(s -> s.getId() + ":" + s.getSummaryLabel() + ":" + s.getPreviewReceiptCount())
            .sorted()
            .reduce((left, right) -> left + "," + right)
            .orElseThrow();
        Account managedAccount = accounts.findById(1L).orElseThrow();
        CustomerProfile managedProfile = profiles.findById(1L).orElseThrow();
        OrderSummary managedOrderSummary = orderSummaries.findById(1L).orElseThrow();
        return "preview=" + preview
            + "\naudit_count=" + previewAudits.count()
            + "\naccounts=" + state
            + "\nprofiles=" + profileState
            + "\norder_summaries=" + orderSummaryState
            + "\nmanaged_account=" + entityManager.contains(managedAccount) + ":" + managedAccount.getDisplayName()
            + "\nmanaged_profile=" + entityManager.contains(managedProfile) + ":" + managedProfile.getTagline()
            + "\nmanaged_order_summary=" + entityManager.contains(managedOrderSummary)
                + ":" + managedOrderSummary.getSummaryLabel();
    }
}
