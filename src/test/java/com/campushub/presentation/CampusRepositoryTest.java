package com.campushub.presentation;

import com.campushub.database.DatabaseInitializer;
import com.campushub.database.SampleDataSeeder;
import com.campushub.database.SchemaExtensions;
import com.campushub.presentation.data.CampusRepository;
import com.campushub.presentation.data.ReportSummary;
import com.campushub.presentation.viewmodel.*;
import com.campushub.services.PasswordHasher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the real repository against a throw-away SQLite file, so the teammates' campushub.db is never touched. */
class CampusRepositoryTest {

    private Path dbFile;
    private String previousDb;
    private CampusRepository repo;
    private Map<String, UserItem> users;
    private Map<String, ResourceItem> resources;
    private final LocalDate day = LocalDate.now().plusDays(3);

    @BeforeEach
    void setUp() throws Exception {
        previousDb = System.getProperty("campushub.db");
        dbFile = Files.createTempFile("campushub-test", ".db");
        System.setProperty("campushub.db", dbFile.toString());
        new DatabaseInitializer().initializeDatabase();
        SchemaExtensions.apply();
        assertTrue(SampleDataSeeder.seedIfEmpty());
        repo = new CampusRepository();
        users = repo.loadUsers().stream().collect(Collectors.toMap(UserItem::name, Function.identity()));
        resources = repo.loadResources().stream().collect(Collectors.toMap(ResourceItem::name, Function.identity()));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (previousDb == null) {
            System.clearProperty("campushub.db");
        } else {
            System.setProperty("campushub.db", previousDb);
        }
        Files.deleteIfExists(dbFile);
    }

    private Map<String, ResourceItem> resourceMap() {
        return repo.loadResources().stream().collect(Collectors.toMap(ResourceItem::id, Function.identity()));
    }

    @Test
    void seedsTheFiveSampleAccountsAndNothingElse() throws Exception {
        assertEquals(List.of("Nour Hassan", "Omar Khaled", "Dr. Layla Mansour", "Karim Adel", "Salma Fathy"),
                repo.loadUsers().stream().map(UserItem::name).toList());
        assertTrue(repo.loadReservations(resourceMap()).isEmpty());
        assertEquals(Role.TEACHING_ASSISTANT, users.get("Omar Khaled").role());
        assertEquals(Role.ADMINISTRATOR, users.get("Salma Fathy").role());
        assertFalse(SampleDataSeeder.seedIfEmpty());
    }

    @Test
    void passwordsAreHashedAndVerified() {
        String hash = PasswordHasher.hash("secret-123");
        assertNotEquals("secret-123", hash);
        assertTrue(PasswordHasher.verify("secret-123", hash));
        assertFalse(PasswordHasher.verify("other", hash));
        assertTrue(repo.authenticate("nour.hassan@campushub.edu", SampleDataSeeder.INITIAL_PASSWORD).isPresent());
        assertTrue(repo.authenticate("s-2024-1182", SampleDataSeeder.INITIAL_PASSWORD).isPresent());
        assertTrue(repo.authenticate("nour.hassan@campushub.edu", "wrong").isEmpty());
    }

    @Test
    void instantBookingIsConfirmedAndBlocksTheSlot() {
        ResourceItem room = resources.get("Study Room A1");
        var first = repo.createReservation(users.get("Nour Hassan"), room, day, LocalTime.of(10, 0), LocalTime.of(12, 0), "Study", 4, "");
        assertTrue(first.isOk(), first.error());
        assertEquals(ReservationStatus.CONFIRMED, first.value().status());
        assertEquals(SlotAvailability.BOOKED, repo.window(room, day, LocalTime.of(11, 0), LocalTime.of(12, 0)));
        assertEquals(SlotAvailability.AVAILABLE, repo.window(room, day, LocalTime.of(12, 0), LocalTime.of(13, 0)));
        var clash = repo.createReservation(users.get("Dr. Layla Mansour"), room, day, LocalTime.of(11, 0), LocalTime.of(13, 0), "Clash", 2, "");
        assertFalse(clash.isOk());
        assertTrue(clash.error().contains("already booked"));
    }

    @Test
    void bookingRulesAreEnforced() {
        UserItem student = users.get("Nour Hassan");
        ResourceItem room = resources.get("Study Room A1");
        assertTrue(repo.createReservation(student, room, day, LocalTime.of(10, 0), LocalTime.of(14, 0), "x", 2, "").error().contains("time limit"));
        assertTrue(repo.createReservation(student, room, day, LocalTime.of(10, 0), LocalTime.of(11, 0), "x", 99, "").error().contains("Capacity"));
        assertTrue(repo.createReservation(student, room, day, LocalTime.of(6, 0), LocalTime.of(7, 0), "x", 1, "").error().contains("open"));
        assertTrue(repo.createReservation(student, resources.get("Electronics Lab"), day, LocalTime.of(10, 0), LocalTime.of(11, 0), "x", 1, "").error().contains("maintenance"));
        assertTrue(repo.createReservation(student, room, LocalDate.now().minusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "x", 1, "").error().contains("past"));
        assertTrue(repo.createReservation(student, resources.get("Chemistry Lab 2"), day, LocalTime.of(10, 0), LocalTime.of(11, 0), "x", 2, "").error().contains("safety training"));
    }

    @Test
    void laboratoriesNeedAFifteenMinuteBuffer() {
        UserItem faculty = users.get("Dr. Layla Mansour");
        ResourceItem lab = resources.get("Chemistry Lab 2");
        assertTrue(repo.createReservation(faculty, lab, day, LocalTime.of(12, 0), LocalTime.of(13, 0), "later", 5, "").isOk());
        assertFalse(repo.createReservation(faculty, lab, day, LocalTime.of(11, 0), LocalTime.of(11, 50), "too close", 5, "").isOk());
        assertTrue(repo.createReservation(faculty, lab, day, LocalTime.of(10, 0), LocalTime.of(11, 45), "gap ok", 5, "").isOk());
    }

    @Test
    void approvalRunsThroughBothStagesForSafetyResources() {
        UserItem faculty = users.get("Dr. Layla Mansour");
        var lab = repo.createReservation(faculty, resources.get("Chemistry Lab 2"), day, LocalTime.of(9, 0), LocalTime.of(11, 0), "Practical", 10, "");
        assertEquals(ReservationStatus.PENDING, lab.value().status());
        Map<String, UserItem> um = repo.loadUsers().stream().collect(Collectors.toMap(UserItem::id, Function.identity()));
        Map<String, ReservationItem> rm = repo.loadReservations(resourceMap()).stream().collect(Collectors.toMap(ReservationItem::id, Function.identity()));
        ApprovalItem approval = repo.loadApprovals(resourceMap(), um, rm).get(0);
        assertEquals(2, approval.totalStages());
        assertTrue(repo.decide(approval.id(), ApprovalState.APPROVED, "Karim Adel", "").isOk());
        assertEquals(ReservationStatus.PENDING, find(lab.value().id()).status(), "still waiting for stage 2");
        assertTrue(repo.decide(approval.id(), ApprovalState.APPROVED, "Karim Adel", "ok").isOk());
        assertEquals(ReservationStatus.APPROVED, find(lab.value().id()).status());
        assertFalse(repo.decide(approval.id(), ApprovalState.REJECTED, "x", "").isOk(), "a decided request cannot be decided again");
    }

    @Test
    void rejectionStopsTheRequestAndFreesTheSlot() {
        UserItem faculty = users.get("Dr. Layla Mansour");
        ResourceItem board = resources.get("Board Room");
        var res = repo.createReservation(faculty, board, day, LocalTime.of(10, 0), LocalTime.of(11, 0), "Board", 8, "");
        Map<String, UserItem> um = repo.loadUsers().stream().collect(Collectors.toMap(UserItem::id, Function.identity()));
        Map<String, ReservationItem> rm = repo.loadReservations(resourceMap()).stream().collect(Collectors.toMap(ReservationItem::id, Function.identity()));
        ApprovalItem approval = repo.loadApprovals(resourceMap(), um, rm).get(0);
        assertTrue(repo.decide(approval.id(), ApprovalState.REJECTED, "Karim Adel", "Not available").isOk());
        assertEquals(ReservationStatus.REJECTED, find(res.value().id()).status());
        assertEquals("Not available", find(res.value().id()).approverNote());
        assertEquals(SlotAvailability.AVAILABLE, repo.window(board, day, LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }

    @Test
    void cancellingNotifiesTheFirstPersonOnTheWaitlist() {
        ResourceItem room = resources.get("Study Room A1");
        var booking = repo.createReservation(users.get("Nour Hassan"), room, day, LocalTime.of(10, 0), LocalTime.of(12, 0), "Study", 4, "");
        UserItem waiting = users.get("Karim Adel");
        assertTrue(repo.joinWaitlist(waiting.id(), room, day, LocalTime.of(10, 0), LocalTime.of(12, 0)).isOk());
        assertFalse(repo.joinWaitlist(waiting.id(), room, day, LocalTime.of(10, 0), LocalTime.of(12, 0)).isOk(), "no duplicate entries");
        assertTrue(repo.cancelReservation(booking.value().id(), "Nour Hassan").isOk());
        assertTrue(repo.loadNotifications(waiting.id()).stream().anyMatch(n -> n.category() == NotificationCategory.WAITLIST && n.title().contains("available")));
        assertTrue(repo.loadWaitlist(waiting.id(), resourceMap()).get(0).slotAvailable());
        assertFalse(repo.cancelReservation(booking.value().id(), "x").isOk(), "cannot cancel twice");
    }

    @Test
    void checkInAndNoShowFollowTheLifecycle() {
        UserItem staff = users.get("Karim Adel");
        var a = repo.createReservation(staff, resources.get("Meeting Room M1"), day, LocalTime.of(9, 0), LocalTime.of(10, 0), "A", 3, "");
        var b = repo.createReservation(staff, resources.get("Meeting Room M4"), day, LocalTime.of(9, 0), LocalTime.of(10, 0), "B", 3, "");
        var start = day.atTime(9, 0);
        assertFalse(repo.checkIn(a.value().id(), start.minusMinutes(11)).isOk(), "too early");
        assertFalse(repo.checkIn(a.value().id(), start.plusMinutes(16)).isOk(), "window closed");
        assertTrue(repo.checkIn(a.value().id(), start.minusMinutes(10)).isOk());
        assertFalse(repo.checkIn(a.value().id(), start).isOk(), "second check-in refused");
        assertTrue(find(a.value().id()).isCheckedIn());
        assertFalse(repo.markNoShow(b.value().id(), start.plusMinutes(14)).isOk(), "grace period not over");
        assertTrue(repo.markNoShow(b.value().id(), start.plusMinutes(15)).isOk());
        assertEquals(ReservationStatus.EXPIRED, find(b.value().id()).status());
        assertTrue(find(b.value().id()).noShow());
        assertFalse(repo.markNoShow(a.value().id(), start.plusHours(1)).isOk(), "checked-in reservations cannot be no-shows");
    }

    @Test
    void waitlistOffersSkipUsersWithoutRequiredTraining() {
        ResourceItem lab = resources.get("Physics Lab 1");
        UserItem faculty = users.get("Dr. Layla Mansour");
        var booking = repo.createReservation(faculty, lab, day, LocalTime.of(10, 0), LocalTime.of(12, 0), "x", 5, "");
        UserItem untrained = users.get("Nour Hassan");
        UserItem trained = users.get("Omar Khaled");
        repo.joinWaitlist(untrained.id(), lab, day, LocalTime.of(10, 0), LocalTime.of(12, 0));
        repo.joinWaitlist(trained.id(), lab, day, LocalTime.of(10, 0), LocalTime.of(12, 0));
        repo.cancelReservation(booking.value().id(), "x");
        assertTrue(repo.loadNotifications(untrained.id()).stream().noneMatch(n -> n.category() == NotificationCategory.WAITLIST && n.title().contains("available")));
        assertTrue(repo.loadNotifications(trained.id()).stream().anyMatch(n -> n.title().contains("available")));
    }

    @Test
    void resourcesCanBeSavedEditedAndDeletedOnlyWhenUnused() {
        var saved = repo.saveResource(new ResourceItem("new", "Test Room", ResourceType.MEETING_ROOM, "Annex", "Floor 1", 5, "desc",
                List.of("Wi-Fi", "Whiteboard"), true, LocalTime.of(8, 0), LocalTime.of(18, 0), "Owner", false, false,
                ResourceStatus.AVAILABLE, null, null, ""));
        assertTrue(saved.isOk(), saved.error());
        ResourceItem stored = repo.loadResources().stream().filter(r -> r.name().equals("Test Room")).findFirst().orElseThrow();
        assertEquals(List.of("Whiteboard", "Wi-Fi"), stored.features());
        assertEquals("Annex", stored.building());
        assertTrue(repo.deleteResource(stored.id()).isOk());
        ResourceItem used = resources.get("Study Room A1");
        repo.createReservation(users.get("Nour Hassan"), used, day, LocalTime.of(10, 0), LocalTime.of(11, 0), "x", 1, "");
        assertFalse(repo.deleteResource(used.id()).isOk());
    }

    @Test
    void accountsRejectDuplicatesAndCanBeSuspended() {
        var added = repo.addUser("New Person", "np@campushub.edu", "N-1", Role.STUDENT);
        assertTrue(added.isOk());
        assertFalse(repo.addUser("Other", "np@campushub.edu", "N-2", Role.STUDENT).isOk());
        assertTrue(repo.authenticate("np@campushub.edu", CampusRepository.DEFAULT_PASSWORD).isPresent());
        assertTrue(repo.updateUser(added.value().withStatus(UserStatus.INACTIVE)).isOk());
        assertTrue(repo.isSuspended("np@campushub.edu"));
        assertTrue(repo.changePassword(added.value().id(), CampusRepository.DEFAULT_PASSWORD, "brand-new-pass").isOk());
        assertTrue(repo.authenticate("np@campushub.edu", "brand-new-pass").isPresent());
    }

    @Test
    void reportsAreComputedFromRealReservations() {
        UserItem student = users.get("Nour Hassan");
        var r = repo.createReservation(student, resources.get("Study Room A1"), day, LocalTime.of(10, 0), LocalTime.of(12, 0), "x", 2, "");
        repo.cancelReservation(r.value().id(), "Nour Hassan");
        repo.createReservation(student, resources.get("Study Room A2"), day, LocalTime.of(10, 0), LocalTime.of(12, 0), "y", 2, "");
        ReportSummary report = ReportSummary.compute("Last 7 days", repo.loadResources(), repo.loadReservations(resourceMap()), day);
        assertEquals(2, report.totalBookings());
        assertEquals(50.0, report.cancellationRatePercent());
        assertEquals(Map.of("Nour Hassan", 1), report.frequentCancellers());
        assertTrue(report.toCsv().startsWith("section,label,value"));
    }

    private ReservationItem find(String id) {
        return repo.loadReservations(resourceMap()).stream().filter(r -> r.id().equals(id)).findFirst().orElseThrow();
    }
}
