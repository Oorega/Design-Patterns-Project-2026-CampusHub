package com.campushub.presentation.navigation;

import com.campushub.presentation.demo.Role;

import java.util.function.Predicate;

/**
 * Every screen that can be shown inside the application shell.
 *
 * <p>Screens with a {@code group} appear in the sidebar. Detail/form screens have no group; they point to a
 * {@code parent} so the sidebar keeps highlighting the related menu entry and the breadcrumb can be built.
 * The {@code access} predicate simulates role-based visibility (real RBAC comes from the Accounts module).
 */
public enum ScreenId {
    // GENERAL
    DASHBOARD("Dashboard", "home", NavGroup.GENERAL, null, r -> true),

    // RESOURCES
    RESOURCE_CATALOG("Resource Catalog", "grid", NavGroup.RESOURCES, null, r -> true),
    SEARCH("Search & Availability", "search", NavGroup.RESOURCES, null, r -> true),
    MY_RESERVATIONS("My Reservations", "clipboard", NavGroup.RESOURCES, null, r -> true),
    CALENDAR("Calendar", "calendar", NavGroup.RESOURCES, null, r -> true),
    WAITLISTS("Waitlists", "clock", NavGroup.RESOURCES, null, r -> true),

    // MANAGEMENT
    MANAGE_RESOURCES("Manage Resources", "building", NavGroup.MANAGEMENT, null, Role::isAdmin),
    APPROVALS("Approval Management", "check-circle", NavGroup.MANAGEMENT, null, Role::isManager),
    CHECK_IN("Check-In Management", "log-in", NavGroup.MANAGEMENT, null, Role::isManager),
    USERS("User Management", "users", NavGroup.MANAGEMENT, null, Role::isAdmin),
    REPORTS("Utilization Reports", "chart", NavGroup.MANAGEMENT, null, Role::isAdmin),

    // PERSONAL
    NOTIFICATIONS("Notifications", "bell", NavGroup.PERSONAL, null, r -> true),
    PROFILE("My Profile", "user", NavGroup.PERSONAL, null, r -> true),
    SETTINGS("Settings", "settings", NavGroup.PERSONAL, null, r -> true),

    // Detail / form screens (not in the sidebar)
    RESOURCE_DETAILS("Resource Details", "grid", null, RESOURCE_CATALOG, r -> true),
    EDIT_RESOURCE("Add / Edit Resource", "edit", null, MANAGE_RESOURCES, Role::isAdmin),
    CREATE_RESERVATION("Create Reservation", "calendar", null, MY_RESERVATIONS, r -> true),
    RESERVATION_DETAILS("Reservation Details", "clipboard", null, MY_RESERVATIONS, r -> true),
    APPROVAL_DETAILS("Approval Details", "check-circle", null, APPROVALS, Role::isManager);

    private final String title;
    private final String icon;
    private final NavGroup group;
    private final ScreenId parent;
    private final Predicate<Role> access;

    ScreenId(String title, String icon, NavGroup group, ScreenId parent, Predicate<Role> access) {
        this.title = title;
        this.icon = icon;
        this.group = group;
        this.parent = parent;
        this.access = access;
    }

    public String title() {
        return title;
    }

    public String icon() {
        return icon;
    }

    public NavGroup group() {
        return group;
    }

    public ScreenId parent() {
        return parent;
    }

    public boolean allowedFor(Role role) {
        return access.test(role);
    }

    /** The sidebar entry that should look "active" while this screen is open. */
    public ScreenId sidebarTarget() {
        return group != null ? this : parent;
    }
}
