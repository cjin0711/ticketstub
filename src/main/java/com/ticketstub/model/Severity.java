package com.ticketstub.model;

public enum Severity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    // moves the ticket up one severity level, stopping at critical
    public Severity escalate() {
        return switch (this) {
            case LOW -> MEDIUM;
            case MEDIUM -> HIGH;
            case HIGH, CRITICAL -> CRITICAL;
        };
    }
}
