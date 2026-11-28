package com.campushub.presentation.components;

import com.campushub.presentation.util.Formats;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;

import java.time.LocalTime;

/** Combo box offering times in 30-minute steps. */
public class TimeBox extends ComboBox<LocalTime> {

    public TimeBox(int fromHour, int toHour, LocalTime selected) {
        for (int h = fromHour; h <= toHour; h++) {
            getItems().add(LocalTime.of(h, 0));
            if (h < toHour) {
                getItems().add(LocalTime.of(h, 30));
            }
        }
        setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalTime t) {
                return t == null ? "" : Formats.time(t);
            }

            @Override
            public LocalTime fromString(String s) {
                return s == null || s.isBlank() ? null : LocalTime.parse(s);
            }
        });
        setValue(selected);
        setVisibleRowCount(8);
    }
}
