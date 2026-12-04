package com.campushub.presentation.viewmodel;

/** Categories of reservable resources (PROJECT_CONTEXT.md §1). */
public enum ResourceType {
    STUDY_ROOM("Study Room", "Study Rooms", "book"),
    LABORATORY("Laboratory", "Laboratories", "flask"),
    MEETING_ROOM("Meeting Room", "Meeting Rooms", "users"),
    LECTURE_ROOM("Lecture Room", "Lecture Rooms", "building"),
    EQUIPMENT("Equipment", "Equipment", "box");

    private final String label;
    private final String plural;
    private final String icon;

    ResourceType(String label, String plural, String icon) {
        this.label = label;
        this.plural = plural;
        this.icon = icon;
    }

    public String label() {
        return label;
    }

    public String plural() {
        return plural;
    }

    public String icon() {
        return icon;
    }

    @Override
    public String toString() {
        return label;
    }
}
