package com.campushub.presentation.navigation;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.EmptyState;
import com.campushub.presentation.screens.BaseScreen;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.ScrollPane;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/**
 * Swaps screens inside the shell's content area. The shell (sidebar + top bar) is never rebuilt, so navigation
 * does not reopen the application window.
 */
public final class NavigationManager {

    private static final int MAX_HISTORY = 30;

    private record Entry(ScreenId id, Object param) {
    }

    private final AppContext ctx;
    private final ObjectProperty<ScreenId> current = new SimpleObjectProperty<>();
    private final Deque<Entry> history = new ArrayDeque<>();
    private ScrollPane host;
    private Entry currentEntry;

    NavigationManager(AppContext ctx) {
        this.ctx = ctx;
    }

    /** Called once by the shell controller with the scroll pane that holds the active screen. */
    public void attach(ScrollPane contentHost) {
        this.host = contentHost;
        history.clear();
        currentEntry = null;
        current.set(null);
    }

    public ReadOnlyObjectProperty<ScreenId> currentProperty() {
        return current;
    }

    public ScreenId current() {
        return current.get();
    }

    public void navigate(ScreenId id) {
        navigate(id, null);
    }

    public void navigate(ScreenId id, Object param) {
        ScreenId target = id;
        Object targetParam = param;
        if (!target.allowedFor(ctx.role())) {
            ctx.toast("“" + target.title() + "” is not available for the " + ctx.role().label() + " role.", BadgeKind.WARNING);
            target = ScreenId.DASHBOARD;
            targetParam = null;
        }
        Entry next = new Entry(target, targetParam);
        if (currentEntry != null && !Objects.equals(currentEntry, next)) {
            history.push(currentEntry);
            while (history.size() > MAX_HISTORY) {
                history.removeLast();
            }
        }
        show(next);
    }

    /** Goes back to the previous screen, or to the dashboard when there is no history. */
    public void back() {
        if (history.isEmpty()) {
            show(new Entry(ScreenId.DASHBOARD, null));
        } else {
            show(history.pop());
        }
    }

    /** Re-creates the current screen so it shows fresh data. */
    public void refresh() {
        if (currentEntry != null) {
            show(currentEntry);
        }
    }

    /** The demo role changed: keep the screen if the new role may see it, otherwise go to the dashboard. */
    public void onRoleChanged() {
        if (currentEntry == null) {
            return;
        }
        if (currentEntry.id().allowedFor(ctx.role())) {
            refresh();
        } else {
            history.clear();
            show(new Entry(ScreenId.DASHBOARD, null));
        }
    }

    private void show(Entry entry) {
        if (host == null) {
            return;
        }
        BaseScreen screen = null;
        try {
            screen = ScreenFactory.create(entry.id(), ctx);
            screen.build(entry.param());
            host.setContent(screen);
        } catch (RuntimeException ex) {
            // A broken screen must never crash the application (PROJECT_CONTEXT §12.4).
            ex.printStackTrace();
            host.setContent(new EmptyState("alert", "Something went wrong",
                    "This screen could not be displayed: " + ex.getClass().getSimpleName()));
            ctx.toast("Could not open " + entry.id().title(), BadgeKind.DANGER);
        }
        host.setVvalue(0);
        currentEntry = entry;
        current.set(entry.id());
    }
}
