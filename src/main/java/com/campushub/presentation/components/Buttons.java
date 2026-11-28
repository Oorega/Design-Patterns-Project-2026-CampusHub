package com.campushub.presentation.components;

import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;

/** Factory for the four button styles of the design system (primary, secondary, danger, ghost icon). */
public final class Buttons {

    private Buttons() {
    }

    public static Button primary(String text, String icon, Runnable action) {
        return create(text, icon, "button-primary", action);
    }

    public static Button secondary(String text, String icon, Runnable action) {
        return create(text, icon, "button-secondary", action);
    }

    public static Button danger(String text, String icon, Runnable action) {
        return create(text, icon, "button-danger", action);
    }

    public static Button dangerOutline(String text, String icon, Runnable action) {
        return create(text, icon, "button-danger-outline", action);
    }

    /** Small icon-only button for table rows and toolbars. */
    public static Button ghost(String icon, String tooltip, Runnable action) {
        Button button = create(null, icon, "button-ghost", action);
        button.setTooltip(new Tooltip(tooltip));
        return button;
    }

    /** Smaller variant for use inside tables and cards. */
    public static Button small(Button button) {
        button.getStyleClass().add("button-sm");
        return button;
    }

    private static Button create(String text, String icon, String styleClass, Runnable action) {
        Button button = new Button(text == null ? "" : text);
        button.getStyleClass().add(styleClass);
        if (icon != null) {
            button.setGraphic(new Icon(icon, 16));
        }
        if (action != null) {
            button.setOnAction(e -> action.run());
        }
        return button;
    }
}
