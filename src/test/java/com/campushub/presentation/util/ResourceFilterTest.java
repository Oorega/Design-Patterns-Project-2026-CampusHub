
package com.campushub.presentation.util;

import com.campushub.presentation.viewmodel.ResourceItem;
import com.campushub.presentation.viewmodel.ResourceType;
import com.campushub.presentation.viewmodel.ResourceStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResourceFilterTest {

    private ResourceItem createResource(
            String name,
            ResourceType type,
            String building,
            String location,
            int capacity,
            List<String> features,
            boolean accessible,
            ResourceStatus status) {

        return new ResourceItem(
                "R1", name, type, building, location, capacity,
                "Test resource", features, accessible,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                "Admin", false, false, status,
                null, null, null
        );
    }

    private ResourceItem studyRoom() {
        return createResource(
                "Quiet Study Room",
                ResourceType.STUDY_ROOM,
                "Building A",
                "Floor 2",
                10,
                List.of("Projector", "Whiteboard"),
                true,
                ResourceStatus.AVAILABLE
        );
    }

    @Test
    void acceptsResourceWhenNoFiltersAreSet() {
        assertTrue(new ResourceFilter().test(studyRoom()));
    }

    @Test
    void filtersByNameIgnoringCase() {
        assertTrue(new ResourceFilter().query("QUIET").test(studyRoom()));
    }

    @Test
    void filtersByBuilding() {
        assertTrue(new ResourceFilter().query("building a").test(studyRoom()));
    }

    @Test
    void filtersByLocation() {
        assertTrue(new ResourceFilter().query("floor 2").test(studyRoom()));
    }

    @Test
    void filtersByFeature() {
        assertTrue(new ResourceFilter().query("whiteboard").test(studyRoom()));
    }

    @Test
    void rejectsResourceWhenSearchDoesNotMatch() {
        assertFalse(new ResourceFilter().query("laboratory").test(studyRoom()));
    }

    @Test
    void filtersByResourceType() {
        assertTrue(new ResourceFilter()
                .type(ResourceType.STUDY_ROOM)
                .test(studyRoom()));

        assertFalse(new ResourceFilter()
                .type(ResourceType.LABORATORY)
                .test(studyRoom()));
    }

    @Test
    void filtersByMinimumCapacity() {
        assertTrue(new ResourceFilter().minCapacity(8).test(studyRoom()));
        assertFalse(new ResourceFilter().minCapacity(12).test(studyRoom()));
    }

    @Test
    void filtersByFeatureIgnoringCase() {
        assertTrue(new ResourceFilter().feature("PROJECTOR").test(studyRoom()));
        assertFalse(new ResourceFilter().feature("Computer").test(studyRoom()));
    }

    @Test
    void filtersAccessibleResourcesOnly() {
        assertTrue(new ResourceFilter().accessibleOnly(true).test(studyRoom()));

        ResourceItem inaccessible = createResource(
                "Room B", ResourceType.STUDY_ROOM,
                "Building B", "Floor 1", 5,
                List.of(), false, ResourceStatus.AVAILABLE
        );

        assertFalse(new ResourceFilter().accessibleOnly(true).test(inaccessible));
    }

    @Test
    void filtersAvailableResourcesOnly() {
        assertTrue(new ResourceFilter().availableOnly(true).test(studyRoom()));

        ResourceItem inUse = createResource(
                "Room C", ResourceType.STUDY_ROOM,
                "Building C", "Floor 1", 5,
                List.of(), true, ResourceStatus.IN_USE
        );

        assertFalse(new ResourceFilter().availableOnly(true).test(inUse));
    }

    @Test
    void combinesMultipleFilters() {
        assertTrue(new ResourceFilter()
                .query("quiet")
                .type(ResourceType.STUDY_ROOM)
                .minCapacity(5)
                .feature("Projector")
                .accessibleOnly(true)
                .availableOnly(true)
                .test(studyRoom()));
    }
}
