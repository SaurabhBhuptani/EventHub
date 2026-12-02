package com.eventhub.eventhub.dto;

/**
 * DTO exposing EventCategory enum values and human-readable display names.
 */
public class CategoryResponse {

    private String name;
    private String displayName;

    public CategoryResponse() {
    }

    public CategoryResponse(String name, String displayName) {
        this.name = name;
        this.displayName = displayName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
