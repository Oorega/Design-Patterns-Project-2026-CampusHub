package com.campushub.presentation.util;

import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/** Loads the central stylesheet and the bundled Poppins fonts. */
public final class Theme {

    private static final String STYLESHEET = "/css/theme.css";
    private static final String[] FONTS = {
            "/fonts/Poppins-Regular.ttf",
            "/fonts/Poppins-Medium.ttf",
            "/fonts/Poppins-Bold.ttf"
    };

    private static boolean fontsLoaded;

    private Theme() {
    }

    public static String stylesheet() {
        URL url = Theme.class.getResource(STYLESHEET);
        if (url == null) {
            throw new IllegalStateException("Missing stylesheet " + STYLESHEET);
        }
        return url.toExternalForm();
    }

    /** Registers the bundled fonts once. Aptos cannot be bundled (proprietary); CSS falls back to Segoe UI. */
    public static synchronized void loadFonts() {
        if (fontsLoaded) {
            return;
        }
        for (String path : FONTS) {
            // Load from a stream, not a URL string: URLs break when the project path contains spaces.
            try (InputStream in = Theme.class.getResourceAsStream(path)) {
                if (in == null || Font.loadFont(in, 12) == null) {
                    System.err.println("CampusHub: could not load font " + path);
                }
            } catch (IOException e) {
                System.err.println("CampusHub: could not read font " + path + " (" + e.getMessage() + ")");
            }
        }
        fontsLoaded = true;
    }
}
