package com.campushub.presentation.viewmodel;

import com.campushub.presentation.util.Formats;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** UI-only view model of a campus resource. The Resources module will provide the real entity. */
public record ResourceItem(
        String id,
        String name,
        ResourceType type,
        String building,
        String location,
        int capacity,
        String description,
        List<String> features,
        boolean accessible,
        LocalTime opensAt,
        LocalTime closesAt,
        String owner,
        boolean requiresApproval,
        boolean requiresSafetyTraining,
        ResourceStatus status,
        LocalDate maintenanceFrom,
        LocalDate maintenanceTo,
        String maintenanceNote) {

    public String hoursLabel() {
        return Formats.range(opensAt, closesAt);
    }

    public String fullLocation() {
        return building + " · " + location;
    }

    public String capacityLabel() {
        return type == ResourceType.EQUIPMENT ? capacity + (capacity == 1 ? " unit" : " units") : capacity + " seats";
    }

    public boolean hasMaintenancePlanned() {
        return maintenanceFrom != null && maintenanceTo != null;
    }

    public String maintenanceLabel() {
        if (!hasMaintenancePlanned()) {
            return "No maintenance scheduled";
        }
        String window = Formats.SHORT_DATE.format(maintenanceFrom) + " – " + Formats.SHORT_DATE.format(maintenanceTo);
        return maintenanceNote == null || maintenanceNote.isBlank() ? window : window + " · " + maintenanceNote;
    }

    public ResourceItem withStatus(ResourceStatus newStatus) {
        return new ResourceItem(id, name, type, building, location, capacity, description, features, accessible,
                opensAt, closesAt, owner, requiresApproval, requiresSafetyTraining, newStatus,
                maintenanceFrom, maintenanceTo, maintenanceNote);
    }

    public ResourceItem withId(String newId) {
        return new ResourceItem(newId, name, type, building, location, capacity, description, features, accessible,
                opensAt, closesAt, owner, requiresApproval, requiresSafetyTraining, status,
                maintenanceFrom, maintenanceTo, maintenanceNote);
    }
}
