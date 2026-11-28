package com.campushub.presentation.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** CampusHub logo images (window/taskbar icon and in-app logo). Loaded from streams so paths with spaces work. */
public final class AppIcons {

    private static final int[] WINDOW_SIZES = {16, 32, 48, 64, 128, 256};

    private AppIcons() {
    }

    /** Icons for {@code Stage.getIcons()}; the OS picks the size it needs (title bar, taskbar, Alt-Tab). */
    public static List<Image> windowIcons() {
        List<Image> icons = new ArrayList<>();
        for (int size : WINDOW_SIZES) {
            Image image = load("/images/app-icon_" + size + ".png");
            if (image != null) {
                icons.add(image);
            }
        }
        return icons;
    }

    /** Purple logo tile for light backgrounds (sidebar). */
    public static ImageView logo(double size) {
        return view("/images/logo.png", size);
    }

    /** White logo tile for the purple login panel. */
    public static ImageView logoLight(double size) {
        return view("/images/logo-light.png", size);
    }

    private static ImageView view(String path, double size) {
        ImageView view = new ImageView(load(path));
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }

    private static Image load(String path) {
        try (InputStream in = AppIcons.class.getResourceAsStream(path)) {
            return in == null ? null : new Image(in);
        } catch (IOException e) {
            System.err.println("CampusHub: could not load image " + path + " (" + e.getMessage() + ")");
            return null;
        }
    }
}
