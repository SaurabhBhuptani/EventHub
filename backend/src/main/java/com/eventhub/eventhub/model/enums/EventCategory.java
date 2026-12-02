package com.eventhub.eventhub.model.enums;

/**
 * Academic event categories shared across database, REST APIs, and UI filters.
 */
public enum EventCategory {
    EXPERT_TALK("Expert Talk"),
    CLUB_EVENT("Club Event"),
    WORKSHOP("Workshop"),
    SEMINAR("Seminar"),
    HACKATHON("Hackathon"),
    CULTURAL("Cultural"),
    SPORTS("Sports"),
    OTHER("Other");

    private final String displayName;

    EventCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
