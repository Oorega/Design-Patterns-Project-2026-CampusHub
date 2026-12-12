
package com.campushub.presentation.viewmodel;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResourceItemTest {

    private ResourceItem createResource(
            ResourceType type,
            int capacity,
            LocalDate maintenanceFrom,
            LocalDate maintenanceTo,
            String maintenanceNote) {

        return new ResourceItem(
                "R1", "Test Resource", type,
                "Building A", "Floor 2", capacity,
                "Test description", List.of("Projector", "WiFi"),
                true, LocalTime.of(9, 0), LocalTime.of(17, 0),
                "Admin", false, false, ResourceStatus.AVAILABLE,
                maintenanceFrom, maintenanceTo, maintenanceNote
        );
    }

    @Test
    void formatsHoursLabel() {
        assertEquals("09:00 – 17:00",
                createResource(ResourceType.STUDY_ROOM, 10, null, null, null)
                        .hoursLabel());
    }

    @Test
    void returnsFullLocation() {
        assertEquals("Building A · Floor 2",
                createResource(ResourceType.STUDY_ROOM, 10, null, null, null)
                        .fullLocation());
    }

    @Test
    void formatsRoomCapacityAsSeats() {
        assertEquals("10 seats",
                createResource(ResourceType.STUDY_ROOM, 10, null, null, null)
                        .capacityLabel());
    }

    @Test
    void formatsSingleEquipmentUnit() {
        assertEquals("1 unit",
                createResource(ResourceType.EQUIPMENT, 1, null, null, null)
                        .capacityLabel());
    }

    @Test
    void formatsMultipleEquipmentUnits() {
        assertEquals("5 units",
                createResource(ResourceType.EQUIPMENT, 5, null, null, null)
                        .capacityLabel());
    }

    @Test
    void returnsFalseWhenMaintenanceIsNotPlanned() {
        assertFalse(createResource(
                ResourceType.STUDY_ROOM, 10, null, null, null
        ).hasMaintenancePlanned());
    }

    @Test
    void returnsTrueWhenMaintenanceIsPlanned() {
        assertTrue(createResource(
                ResourceType.STUDY_ROOM, 10,
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 17), null
        ).hasMaintenancePlanned());
    }

    @Test
    void returnsDefaultMaintenanceLabel() {
        assertEquals("No maintenance scheduled",
                createResource(ResourceType.STUDY_ROOM, 10, null, null, null)
                        .maintenanceLabel());
    }

    @Test
    void formatsMaintenanceWindowWithoutNote() {
        assertEquals("15 Dec – 17 Dec",
                createResource(
                        ResourceType.STUDY_ROOM, 10,
                        LocalDate.of(2026, 12, 15),
                        LocalDate.of(2026, 12, 17), null
                ).maintenanceLabel());
    }

    @Test
    void includesMaintenanceNote() {
        assertEquals("15 Dec – 17 Dec · Electrical work",
                createResource(
                        ResourceType.STUDY_ROOM, 10,
                        LocalDate.of(2026, 12, 15),
                        LocalDate.of(2026, 12, 17), "Electrical work"
                ).maintenanceLabel());
    }

    @Test
    void withStatusCreatesUpdatedResource() {
        ResourceItem original = createResource(
                ResourceType.STUDY_ROOM, 10, null, null, null
        );

        ResourceItem updated = original.withStatus(ResourceStatus.IN_USE);

        assertEquals(ResourceStatus.IN_USE, updated.status());
        assertEquals(original.id(), updated.id());
        assertEquals(original.name(), updated.name());
        assertEquals(ResourceStatus.AVAILABLE, original.status());
    }

    @Test
    void withIdCreatesResourceWithNewId() {
        ResourceItem original = createResource(
                ResourceType.STUDY_ROOM, 10, null, null, null
        );

        ResourceItem updated = original.withId("R2");

        assertEquals("R2", updated.id());
        assertEquals(original.name(), updated.name());
        assertEquals(original.status(), updated.status());
        assertEquals("R1", original.id());
    }
}
