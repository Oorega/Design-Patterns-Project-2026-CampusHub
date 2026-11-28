package com.campushub.presentation.components;

/** Semantic colour of a badge/toast/banner. Mapped to the official palette in theme.css. */
public enum BadgeKind {
    PRIMARY("primary"),   // Accent 1 – brand
    SUCCESS("success"),   // Accent 3 – positive / completed
    INFO("info"),         // Accent 4 – informational
    WARNING("warning"),   // Accent 5 – pending / attention
    DANGER("danger"),     // Accent 6 – errors / cancellations
    NEUTRAL("neutral");

    private final String css;

    BadgeKind(String css) {
        this.css = css;
    }

    public String css() {
        return css;
    }
}
