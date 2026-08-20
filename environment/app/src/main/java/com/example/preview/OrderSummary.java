package com.example.preview;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_summaries")
public class OrderSummary {
    @Id
    private Long id;
    private String summaryLabel;
    private long previewReceiptCount;

    protected OrderSummary() { }

    public Long getId() { return id; }
    public String getSummaryLabel() { return summaryLabel; }
    public void setSummaryLabel(String summaryLabel) { this.summaryLabel = summaryLabel; }
    public long getPreviewReceiptCount() { return previewReceiptCount; }
    public void recordPreviewReceipt() { previewReceiptCount++; }

    public OrderSummary previewCopy() {
        OrderSummary copy = new OrderSummary();
        copy.id = id;
        copy.summaryLabel = summaryLabel;
        copy.previewReceiptCount = previewReceiptCount;
        return copy;
    }
}
