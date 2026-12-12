
package com.campushub.database.dao;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class FeaturePrerequisiteMaintenanceDAOTest extends DatabaseTestBase {

    @Test
    void testFeaturePrerequisiteAndMaintenanceDAOs() throws SQLException {

        BuildingDAO buildingDAO = new BuildingDAO();
        RoomDAO roomDAO = new RoomDAO();

        FeatureDAO featureDAO = new FeatureDAO();
        ResourceFeatureDAO resourceFeatureDAO = new ResourceFeatureDAO();

        PrerequisiteDAO prerequisiteDAO = new PrerequisiteDAO();
        ResourcePrerequisiteDAO resourcePrerequisiteDAO =
                new ResourcePrerequisiteDAO();

        MaintenancePeriodDAO maintenanceDAO = new MaintenancePeriodDAO();

        String suffix = String.valueOf(System.currentTimeMillis());

        int buildingId = -1;
        int roomId = -1;
        int featureId = -1;
        int prerequisiteId = -1;
        int buildingMaintenanceId = -1;
        int resourceMaintenanceId = -1;

        try {
            // Create a building and room for the relationship tests
            buildingId = buildingDAO.addBuilding(
                    "Test Building " + suffix,
                    "Test Location",
                    "University",
                    java.time.LocalTime.of(8, 0),
                    java.time.LocalTime.of(20, 0)
            );

            roomId = roomDAO.addRoom(
                    "Test Room " + suffix,
                    buildingId,
                    "STUDY_ROOM",
                    2,
                    20,
                    "Test room",
                    true
            );

            assertTrue(buildingId > 0);
            assertTrue(roomId > 0);

            // Feature tests
            String featureName = "Test Feature " + suffix;

            featureId = featureDAO.addFeature(featureName);

            assertTrue(featureId > 0);
            assertNotNull(featureDAO.getFeatureById(featureId));
            assertNotNull(featureDAO.getFeatureByName(featureName));
            assertFalse(featureDAO.getAllFeatures().isEmpty());

            assertTrue(resourceFeatureDAO.addFeatureToResource(
                    roomId, featureId));

            assertEquals(1,
                    resourceFeatureDAO.getResourceFeatures(roomId).size());

            assertEquals(1,
                    resourceFeatureDAO.getFeaturesByResource(roomId).size());

            assertTrue(resourceFeatureDAO.getResourcesByFeature(featureId)
                    .contains(roomId));

            assertTrue(resourceFeatureDAO.removeFeatureFromResource(
                    roomId, featureId));

            assertTrue(featureDAO.updateFeature(
                    featureId, "Updated Feature " + suffix));

            assertTrue(featureDAO.deleteFeature(featureId));
            featureId = -1;

            // Prerequisite tests
            String prerequisiteName = "Test Prerequisite " + suffix;

            prerequisiteId = prerequisiteDAO.addPrerequisite(
                    prerequisiteName, "Test description");

            assertTrue(prerequisiteId > 0);
            assertNotNull(prerequisiteDAO.getPrerequisiteById(prerequisiteId));
            assertNotNull(prerequisiteDAO.getPrerequisiteByName(
                    prerequisiteName));
            assertFalse(prerequisiteDAO.getAllPrerequisites().isEmpty());

            assertTrue(resourcePrerequisiteDAO.addPrerequisiteToResource(
                    roomId, prerequisiteId));

            assertEquals(1,
                    resourcePrerequisiteDAO
                            .getResourcePrerequisites(roomId).size());

            assertEquals(1,
                    resourcePrerequisiteDAO
                            .getPrerequisitesByResource(roomId).size());

            assertTrue(resourcePrerequisiteDAO
                    .getResourcesByPrerequisite(prerequisiteId)
                    .contains(roomId));

            assertTrue(resourcePrerequisiteDAO.removePrerequisiteFromResource(
                    roomId, prerequisiteId));

            assertTrue(prerequisiteDAO.updatePrerequisite(
                    prerequisiteId,
                    "Updated Prerequisite " + suffix,
                    "Updated description"));

            assertTrue(prerequisiteDAO.deletePrerequisite(prerequisiteId));
            prerequisiteId = -1;

            // Maintenance tests
            LocalDateTime start = LocalDateTime.of(2030, 5, 10, 10, 0);
            LocalDateTime end = LocalDateTime.of(2030, 5, 10, 12, 0);

            buildingMaintenanceId = maintenanceDAO.addBuildingMaintenance(
                    buildingId, start, end, "Building maintenance");

            resourceMaintenanceId = maintenanceDAO.addResourceMaintenance(
                    roomId, start, end, "Room maintenance");

            assertTrue(buildingMaintenanceId > 0);
            assertTrue(resourceMaintenanceId > 0);

            assertNotNull(maintenanceDAO.getMaintenanceById(
                    buildingMaintenanceId));

            assertEquals(1,
                    maintenanceDAO.getMaintenanceByBuilding(buildingId).size());

            assertEquals(1,
                    maintenanceDAO.getMaintenanceByResource(roomId).size());

            assertFalse(maintenanceDAO.getAllMaintenance().isEmpty());

            // Overlap checks
            assertTrue(maintenanceDAO.hasBuildingMaintenanceOverlap(
                    buildingId,
                    start.plusMinutes(30),
                    end.plusMinutes(30)
            ));

            assertTrue(maintenanceDAO.hasResourceMaintenanceOverlap(
                    roomId,
                    start.plusMinutes(30),
                    end.plusMinutes(30)
            ));

            assertFalse(maintenanceDAO.hasResourceMaintenanceOverlap(
                    roomId,
                    end,
                    end.plusHours(1)
            ));

            // Update and cancel maintenance
            assertTrue(maintenanceDAO.updateMaintenance(
                    resourceMaintenanceId,
                    start.plusDays(1),
                    end.plusDays(1),
                    "Updated room maintenance"
            ));

            assertTrue(maintenanceDAO.cancelMaintenance(
                    resourceMaintenanceId));
            resourceMaintenanceId = -1;

            assertTrue(maintenanceDAO.cancelMaintenance(
                    buildingMaintenanceId));
            buildingMaintenanceId = -1;

        } finally {
            // Remove any remaining test data
            if (featureId > 0) {
                resourceFeatureDAO.removeFeatureFromResource(roomId, featureId);
                featureDAO.deleteFeature(featureId);
            }

            if (prerequisiteId > 0) {
                resourcePrerequisiteDAO.removePrerequisiteFromResource(
                        roomId, prerequisiteId);
                prerequisiteDAO.deletePrerequisite(prerequisiteId);
            }

            if (resourceMaintenanceId > 0) {
                maintenanceDAO.cancelMaintenance(resourceMaintenanceId);
            }

            if (buildingMaintenanceId > 0) {
                maintenanceDAO.cancelMaintenance(buildingMaintenanceId);
            }

            if (roomId > 0) {
                roomDAO.deleteRoom(roomId);
            }

            if (buildingId > 0) {
                buildingDAO.deleteBuilding(buildingId);
            }
        }
    }
}
