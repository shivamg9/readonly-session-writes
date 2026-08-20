package com.example.preview;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    private Long id;
    private String displayName;
    private long balanceCents;
    private long previewRunCount;

    protected Account() { }

    public Long getId() { return id; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public long getBalanceCents() { return balanceCents; }
    public long getPreviewRunCount() { return previewRunCount; }
    public void recordPreviewRun() { previewRunCount++; }

    public Account previewCopy() {
        Account copy = new Account();
        copy.id = id;
        copy.displayName = displayName;
        copy.balanceCents = balanceCents;
        copy.previewRunCount = previewRunCount;
        return copy;
    }
}
