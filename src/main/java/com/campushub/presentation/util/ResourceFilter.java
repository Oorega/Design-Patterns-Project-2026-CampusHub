package com.campushub.presentation.util;

import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.viewmodel.ResourceType;

import java.util.Locale;

/** Mutable filter criteria shared by the Resource Catalog, Search & Availability and Manage Resources screens. */
public final class ResourceFilter {

    private String query = "";
    private ResourceType type;          // null = all types
    private int minCapacity;            // 0 = any
    private String feature;             // null = any feature
    private boolean accessibleOnly;
    private boolean availableOnly;

    public ResourceFilter query(String value) {
        this.query = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        return this;
    }

    public ResourceFilter type(ResourceType value) {
        this.type = value;
        return this;
    }

    public ResourceFilter minCapacity(int value) {
        this.minCapacity = value;
        return this;
    }

    public ResourceFilter feature(String value) {
        this.feature = value;
        return this;
    }

    public ResourceFilter accessibleOnly(boolean value) {
        this.accessibleOnly = value;
        return this;
    }

    public ResourceFilter availableOnly(boolean value) {
        this.availableOnly = value;
        return this;
    }

    public boolean test(ResourceItem r) {
        if (!query.isEmpty()) {
            String haystack = (r.name() + " " + r.building() + " " + r.location() + " " + r.type().label() + " "
                    + String.join(" ", r.features())).toLowerCase(Locale.ROOT);
            if (!haystack.contains(query)) {
                return false;
            }
        }
        if (type != null && r.type() != type) {
            return false;
        }
        if (minCapacity > 0 && r.capacity() < minCapacity) {
            return false;
        }
        if (feature != null && r.features().stream().noneMatch(f -> f.equalsIgnoreCase(feature))) {
            return false;
        }
        if (accessibleOnly && !r.accessible()) {
            return false;
        }
        return !availableOnly || r.status() == com.campushub.presentation.viewmodel.ResourceStatus.AVAILABLE;
    }
}
