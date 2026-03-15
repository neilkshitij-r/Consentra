package com.ray.consentra;

public class Agreement {

    public String id;
    public String ownerId;
    public String recipientEmail;
    public String createdBy;
    public String content;
    public String hash;
    public String status;
    public long timestamp;

    // NEW FIELDS
    public int decisionCount;
    public boolean closed;

    public Agreement() {
        // Required for Firestore
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getContent() {
        return content;
    }

    public String getHash() {
        return hash;
    }

    public String getStatus() {
        return status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public int getDecisionCount() {
        return decisionCount;
    }

    public boolean isClosed() {
        return closed;
    }

}