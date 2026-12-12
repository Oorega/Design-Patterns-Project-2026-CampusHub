
package com.campushub.resource;

import com.campushub.reservation.strategies.LabBufferConflictStrategy;
import com.campushub.reservation.strategies.StandardConflictStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceFactoryTest {

    @Test
    void equipmentCreatorCreatesEquipmentUnit() {
        BookableResource resource =
                new EquipmentCreator().createResource("Projector");

        assertInstanceOf(EquipmentUnit.class, resource);
        assertEquals("Projector", resource.getName());
        assertEquals("Equipment", resource.getTypeName());
        assertFalse(resource.needsSafetyReview());
        assertFalse(resource.needsAdminApproval());
        assertInstanceOf(StandardConflictStrategy.class,
                resource.getConflictStrategy());
    }

    @Test
    void laboratoryCreatorCreatesLaboratory() {
        BookableResource resource =
                new LaboratoryCreator().createResource("Chemistry Lab");

        assertInstanceOf(Laboratory.class, resource);
        assertEquals("Chemistry Lab", resource.getName());
        assertEquals("Laboratory", resource.getTypeName());
        assertTrue(resource.needsSafetyReview());
        assertTrue(resource.needsAdminApproval());
        assertInstanceOf(LabBufferConflictStrategy.class,
                resource.getConflictStrategy());
    }

    @Test
    void studyRoomCreatorCreatesStudyRoom() {
        BookableResource resource =
                new StudyRoomCreator().createResource("Room A");

        assertInstanceOf(StudyRoom.class, resource);
        assertEquals("Room A", resource.getName());
        assertEquals("Study Room", resource.getTypeName());
        assertFalse(resource.needsSafetyReview());
        assertFalse(resource.needsAdminApproval());
        assertInstanceOf(StandardConflictStrategy.class,
                resource.getConflictStrategy());
    }

    @Test
    void equipmentCreatorOpensResourceForBooking() {
        BookableResource resource =
                new EquipmentCreator().openForBooking("Camera");

        assertInstanceOf(EquipmentUnit.class, resource);
        assertEquals("Camera", resource.getName());
    }

    @Test
    void laboratoryCreatorOpensResourceForBooking() {
        BookableResource resource =
                new LaboratoryCreator().openForBooking("Physics Lab");

        assertInstanceOf(Laboratory.class, resource);
        assertEquals("Physics Lab", resource.getName());
    }

    @Test
    void studyRoomCreatorOpensResourceForBooking() {
        BookableResource resource =
                new StudyRoomCreator().openForBooking("Room B");

        assertInstanceOf(StudyRoom.class, resource);
        assertEquals("Room B", resource.getName());
    }

    @Test
    void resourcesWithSameNameKeepTheirOwnTypes() {
        BookableResource equipment =
                new EquipmentCreator().createResource("Shared Name");

        BookableResource laboratory =
                new LaboratoryCreator().createResource("Shared Name");

        assertEquals(equipment.getName(), laboratory.getName());
        assertNotEquals(equipment.getTypeName(), laboratory.getTypeName());
    }
}
