package com.example.preview;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "preview_audits")
public class PreviewAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long accountId;
    private String previewText;

    protected PreviewAudit() { }

    public PreviewAudit(Long accountId, String previewText) {
        this.accountId = accountId;
        this.previewText = previewText;
    }
}
