package com.hostiletame.api;

import java.util.Locale;

public enum TameMode {
    FOLLOW("Follow"),
    STAY("Stay"),
    WANDER("Wander");

    private final String displayName;

    TameMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public TameMode next() {
        return switch (this) {
            case FOLLOW -> STAY;
            case STAY -> WANDER;
            case WANDER -> FOLLOW;
        };
    }

    public static TameMode fromString(String value) {
        if (value == null) return FOLLOW;
        return switch (value.toUpperCase(Locale.ROOT)) {
            case "STAY", "SIT" -> STAY;
            case "WANDER", "ROAM" -> WANDER;
            default -> FOLLOW;
        };
    }
}
