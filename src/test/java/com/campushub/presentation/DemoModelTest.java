package com.campushub.presentation;

import com.campushub.presentation.demo.ApprovalState;
import com.campushub.presentation.demo.DemoDataStore;
import com.campushub.presentation.demo.ReportData;
import com.campushub.presentation.demo.ReservationStatus;
import com.campushub.presentation.demo.ResourceItem;
import com.campushub.presentation.demo.ResourceStatus;
import com.campushub.presentation.demo.ResourceType;
import com.campushub.presentation.demo.Role;
import com.campushub.presentation.demo.SimulatedAvailability;
import com.campushub.presentation.demo.SlotAvailability;
import com.campushub.presentation.demo.WaitlistItem;
import com.campushub.presentation.util.ResourceFilter;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sanity tests for the GUI demo data and helpers (no JavaFX toolkit needed). */
class DemoModelTest {

    private static ResourceItem resource(String id, ResourceType type, int capacity, boolean accessible,
                                         LocalDate maintFrom, LocalDate maintTo) {
        return new ResourceItem(id, "Room " + id, type, "Library", "F1", capacity, "d", List.of("Projector"), accessible,
                LocalTime.of(8, 0), LocalTime.of(20, 0), "owner", false, false, ResourceStatus.AVAILABLE,
                maintFrom, maintTo, "");
    }

    @Test
    void maintenanceAndOperatingHoursBlockSlots() {
        LocalDate day = LocalDate.of(2030, 1, 3);
        ResourceItem inMaintenance = resource("B", ResourceType.LABORATORY, 20, false, day.minusDays(1), day.plusDays(1));
        ResourceItem normal = resource("A", ResourceType.STUDY_ROOM, 6, true, null, null);
        assertEquals(SlotAvailability.MAINTENANCE, SimulatedAvailability.slot(inMaintenance, day, 10));
        assertEquals(SlotAvailability.CLOSED, SimulatedAvailability.slot(normal, day, 6));
        assertEquals(SlotAvailability.CLOSED, SimulatedAvailability.slot(normal, day, 20));
    }

    @Test
    void resourceFilterCombinesCriteria() {
        ResourceItem lab = resource("L", ResourceType.LABORATORY, 20, false, null, null);
        ResourceItem room = resource("R", ResourceType.STUDY_ROOM, 6, true, null, null);
        assertTrue(new ResourceFilter().type(ResourceType.LABORATORY).minCapacity(10).test(lab));
        assertFalse(new ResourceFilter().type(ResourceType.LABORATORY).test(room));
        assertTrue(new ResourceFilter().accessibleOnly(true).feature("projector").test(room));
        assertFalse(new ResourceFilter().accessibleOnly(true).test(lab));
    }

    @Test
    void reportSeriesHaveMatchingLengths() {
        for (String range : ReportData.RANGES) {
            ReportData d = ReportData.forRange(range);
            assertEquals(d.trendLabels().size(), d.trendReservations().size());
            assertEquals(d.trendLabels().size(), d.trendCancellations().size());
        }
    }

    @Test
    void waitlistJoinAndLeaveAdjustTheQueue() {
        WaitlistItem w = new WaitlistItem("w", "R", "Room", ResourceType.STUDY_ROOM, LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(10, 0), false, 0, 3, false);
        WaitlistItem joined = w.withJoined(true);
        assertEquals(4, joined.position());
        assertEquals(3, joined.withJoined(false).queueSize());
    }

    @Test
    void demoStoreSimulatesApprovalFlow() {
        DemoDataStore store = new DemoDataStore();
        var pending = store.approvals().stream().filter(a -> a.state() == ApprovalState.PENDING).findFirst().orElseThrow();
        store.decide(pending.id(), ApprovalState.APPROVED, "Tester", "");
        assertEquals(ApprovalState.APPROVED, store.findApproval(pending.id()).orElseThrow().state());
        assertEquals(ReservationStatus.APPROVED, store.findReservation(pending.reservationId()).orElseThrow().status());
    }

    @Test
    void approvalRequiredResourcesCreatePendingReservations() {
        DemoDataStore store = new DemoDataStore();
        ResourceItem lab = store.findResource("R-201").orElseThrow();
        var created = store.createReservation(store.userForRole(Role.STUDENT), lab, LocalDate.now().plusDays(5),
                LocalTime.of(10, 0), LocalTime.of(11, 0), "Experiment", 4, "");
        assertEquals(ReservationStatus.PENDING, created.status());
        assertTrue(store.approvals().stream().anyMatch(a -> a.reservationId().equals(created.id())));
    }
}
