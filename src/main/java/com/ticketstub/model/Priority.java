package com.ticketstub.model;

public enum Priority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    // turns a combined score into one of the app's priority levels
    public static Priority fromScore(int score) {
        if (score <= 1) {
            return LOW;
        }
        if (score <= 3) {
            return MEDIUM;
        }
        if (score <= 6) {
            return HIGH;
        }
        return CRITICAL;
    }
}
