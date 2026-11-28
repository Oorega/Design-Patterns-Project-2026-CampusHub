package com.campushub.presentation.navigation;

/** Sidebar sections (PROJECT_CONTEXT task §4). */
public enum NavGroup {
    GENERAL("GENERAL"),
    RESOURCES("RESOURCES"),
    MANAGEMENT("MANAGEMENT"),
    PERSONAL("PERSONAL");

    private final String label;

    NavGroup(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
