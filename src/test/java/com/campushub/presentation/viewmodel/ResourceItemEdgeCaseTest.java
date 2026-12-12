
package com.campushub.presentation.viewmodel;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResourceItemEdgeCaseTest {

    private ResourceItem createResource(
            LocalDate maintenanceFrom,
            LocalDate maintenanceTo,
            String maintenanceNote) {

        return new ResourceItem(
                "R1",
                "Test Resource",
                ResourceType.STUDY_ROOM,
                "Building A",
                "Floor 1",
                20,
                "Test description",
                List.of("WiFi"),
                true,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                "University",
                false,
                false,
                ResourceStatus.AVAILABLE,
                maintenanceFrom,
                maintenanceTo,
                maintenanceNote
        );
    }

    @Test
    void maintenanceNotPlannedWhenEndDateIsNull() {
        ResourceItem item = createResource(
                LocalDate.of(2026, 12, 15),
                null,
                "Maintenance"
        );

        assertFalse(item.hasMaintenancePlanned());
        assertEquals("No maintenance scheduled", item.maintenanceLabel());
    }

    @Test
    void maintenanceLabelDoesNotAppendBlankNote() {
        ResourceItem item = createResource(
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 20),
                "   "
        );

        assertTrue(item.hasMaintenancePlanned());
        assertFalse(item.maintenanceLabel().contains("   "));
    }
}
