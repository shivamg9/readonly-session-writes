package com.example.preview;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_profiles")
public class CustomerProfile {
    @Id
    private Long id;
    private String tagline;
    private String lastAuditCode;

    protected CustomerProfile() { }

    public Long getId() { return id; }
    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }
    public String getLastAuditCode() { return lastAuditCode; }
    public void setLastAuditCode(String lastAuditCode) { this.lastAuditCode = lastAuditCode; }

    public CustomerProfile previewCopy() {
        CustomerProfile copy = new CustomerProfile();
        copy.id = id;
        copy.tagline = tagline;
        copy.lastAuditCode = lastAuditCode;
        return copy;
    }
}
