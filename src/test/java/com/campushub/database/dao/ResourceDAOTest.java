
package com.campushub.database.dao;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ResourceDAOTest extends DatabaseTestBase {

    @Test
    void testResourceDAOs() throws SQLException {

        BuildingDAO buildingDAO = new BuildingDAO();
        ResourceDAO resourceDAO = new ResourceDAO();
        RoomDAO roomDAO = new RoomDAO();
        EquipmentDAO equipmentDAO = new EquipmentDAO();

        String suffix = String.valueOf(System.currentTimeMillis());

        int buildingId = -1;
        int roomId = -1;
        int equipmentId = -1;

        try {
            // 1. Create a building
            buildingId = buildingDAO.addBuilding(
                    "Test Building " + suffix,
                    "Test Location",
                    "University",
                    LocalTime.of(8, 0),
                    LocalTime.of(20, 0)
            );

            assertTrue(buildingId > 0);
            assertNotNull(buildingDAO.getBuildingById(buildingId));
            assertNotNull(buildingDAO.getBuildingByName(
                    "Test Building " + suffix
            ));

            // 2. Create a room
            roomId = roomDAO.addRoom(
                    "Test Room " + suffix,
                    buildingId,
                    "STUDY_ROOM",
                    2,
                    20,
                    "Test room description",
                    true
            );

            assertTrue(roomId > 0);
            assertNotNull(roomDAO.getRoomById(roomId));
            assertNotNull(resourceDAO.getResourceById(roomId));

            // 3. Create equipment
            equipmentId = equipmentDAO.addEquipment(
                    "Test Equipment " + suffix,
                    buildingId,
                    "PROJECTOR",
                    "Test equipment description"
            );

            assertTrue(equipmentId > 0);
            assertNotNull(equipmentDAO.getEquipmentById(equipmentId));
            assertNotNull(resourceDAO.getResourceById(equipmentId));

            // 4. Test resource filtering
            assertTrue(resourceDAO.getResourcesByBuilding(buildingId).size() >= 2);
            assertFalse(resourceDAO.getResourcesByType("ROOM").isEmpty());
            assertFalse(resourceDAO.getResourcesByType("EQUIPMENT").isEmpty());

            // 5. Test room filtering
            assertFalse(roomDAO.getRoomsByType("STUDY_ROOM").isEmpty());
            assertFalse(roomDAO.getRoomsByMinimumCapacity(20).isEmpty());
            assertFalse(roomDAO.getRoomsByFloor(2).isEmpty());
            assertFalse(roomDAO.getRoomsByAccessibility(true).isEmpty());

            // 6. Test equipment filtering
            assertFalse(equipmentDAO.getEquipmentByType("PROJECTOR").isEmpty());

            // 7. Test updates
            assertTrue(buildingDAO.updateBuilding(
                    buildingId,
                    "Updated Building " + suffix,
                    "Updated Location",
                    "University",
                    LocalTime.of(7, 0),
                    LocalTime.of(21, 0)
            ));

            assertTrue(roomDAO.updateRoom(
                    roomId,
                    "LAB",
                    3,
                    30,
                    "Updated room",
                    false
            ));

            assertTrue(equipmentDAO.updateEquipment(
                    equipmentId,
                    "COMPUTER",
                    "Updated equipment"
            ));

            assertTrue(resourceDAO.updateResource(
                    equipmentId,
                    "Updated Equipment " + suffix,
                    "EQUIPMENT",
                    buildingId
            ));

            // 8. Test deletion
            assertTrue(roomDAO.deleteRoom(roomId));
            roomId = -1;

            assertTrue(equipmentDAO.deleteEquipment(equipmentId));
            equipmentId = -1;

            assertTrue(buildingDAO.deleteBuilding(buildingId));
            buildingId = -1;

        } finally {
            // Cleanup if an assertion or operation fails
            if (roomId > 0) roomDAO.deleteRoom(roomId);
            if (equipmentId > 0) equipmentDAO.deleteEquipment(equipmentId);
            if (buildingId > 0) buildingDAO.deleteBuilding(buildingId);
        }
    }
}
