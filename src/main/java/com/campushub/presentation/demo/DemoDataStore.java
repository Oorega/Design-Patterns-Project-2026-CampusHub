package com.campushub.presentation.demo;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.util.Formats;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.IntegerBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * In-memory sample data that makes every screen look populated.
 *
 * <p><b>This class is a GUI stand-in only.</b> It performs no conflict checking, no eligibility checks and no
 * persistence. When the backend modules are ready, the screens should call the real services instead; each
 * mutating method below is annotated with the module that will replace it.
 */
public final class DemoDataStore {

    private final ObservableList<ResourceItem> resources = FXCollections.observableArrayList();
    private final ObservableList<ReservationItem> reservations = FXCollections.observableArrayList();
    private final ObservableList<ApprovalItem> approvals = FXCollections.observableArrayList();
    private final ObservableList<WaitlistItem> waitlist = FXCollections.observableArrayList();
    private final ObservableList<NotificationItem> notifications = FXCollections.observableArrayList();
    private final ObservableList<UserItem> users = FXCollections.observableArrayList();
    private final ObservableList<ActivityItem> activity = FXCollections.observableArrayList();
    private final IntegerBinding unreadCount =
            Bindings.createIntegerBinding(() -> (int) notifications.stream().filter(n -> !n.read()).count(), notifications);

    private int nextResource;
    private int nextReservation;
    private int nextApproval;
    private int nextNotification;
    private int nextUser;

    public DemoDataStore() {
        seed();
    }

    /** Restores the original sample data (used by Settings → Reset demo data). */
    public void reset() {
        resources.clear();
        reservations.clear();
        approvals.clear();
        waitlist.clear();
        notifications.clear();
        users.clear();
        activity.clear();
        seed();
    }

    // ------------------------------------------------------------------ accessors

    public ObservableList<ResourceItem> resources() {
        return resources;
    }

    public ObservableList<ReservationItem> reservations() {
        return reservations;
    }

    public ObservableList<ApprovalItem> approvals() {
        return approvals;
    }

    public ObservableList<WaitlistItem> waitlist() {
        return waitlist;
    }

    public ObservableList<NotificationItem> notifications() {
        return notifications;
    }

    public ObservableList<UserItem> users() {
        return users;
    }

    public ObservableList<ActivityItem> activity() {
        return activity;
    }

    public IntegerBinding unreadCountBinding() {
        return unreadCount;
    }

    public List<String> buildings() {
        return resources.stream().map(ResourceItem::building).distinct().sorted().toList();
    }

    public Optional<ResourceItem> findResource(String id) {
        return resources.stream().filter(r -> r.id().equals(id)).findFirst();
    }

    public Optional<ReservationItem> findReservation(String id) {
        return reservations.stream().filter(r -> r.id().equals(id)).findFirst();
    }

    public Optional<ApprovalItem> findApproval(String id) {
        return approvals.stream().filter(a -> a.id().equals(id)).findFirst();
    }

    public Optional<UserItem> findUser(String id) {
        return users.stream().filter(u -> u.id().equals(id)).findFirst();
    }

    /** The demo account used when signing in "as" a role. */
    public UserItem userForRole(Role role) {
        return switch (role) {
            case STUDENT -> findUser("u-student").orElseThrow();
            case TEACHING_ASSISTANT -> findUser("u-ta").orElseThrow();
            case FACULTY -> findUser("u-faculty").orElseThrow();
            case STAFF -> findUser("u-staff").orElseThrow();
            case ADMINISTRATOR -> findUser("u-admin").orElseThrow();
        };
    }

    /** Managers (staff/admin) see every reservation, everybody else only their own. */
    public List<ReservationItem> visibleReservations(UserItem user) {
        return reservations.stream()
                .filter(r -> user.role().isManager() || r.userId().equals(user.id()))
                .toList();
    }

    // ------------------------------------------------------------------ resources  (→ Resources module)

    public ResourceItem addResource(ResourceItem draft) {
        ResourceItem created = draft.withId("R-" + (++nextResource));
        resources.add(0, created);
        addActivity("Resource “" + created.name() + "” was added to the catalog", "building", BadgeKind.PRIMARY);
        return created;
    }

    public void updateResource(ResourceItem updated) {
        for (int i = 0; i < resources.size(); i++) {
            if (resources.get(i).id().equals(updated.id())) {
                resources.set(i, updated);
                addActivity("Resource “" + updated.name() + "” was updated", "edit", BadgeKind.INFO);
                return;
            }
        }
    }

    public void deleteResource(String id) {
        findResource(id).ifPresent(r -> {
            resources.remove(r);
            addActivity("Resource “" + r.name() + "” was removed", "trash", BadgeKind.DANGER);
        });
    }

    // ------------------------------------------------------------------ reservations  (→ Reservations module)

    /** Creates a sample reservation. No conflict or eligibility check is performed in the GUI phase. */
    public ReservationItem createReservation(UserItem user, ResourceItem resource, LocalDate date, LocalTime start,
                                             LocalTime end, String purpose, int attendees, String notes) {
        ReservationStatus status = resource.requiresApproval() ? ReservationStatus.PENDING : ReservationStatus.CONFIRMED;
        ReservationItem created = new ReservationItem("RES-" + (++nextReservation), user.id(), user.name(),
                resource.id(), resource.name(), resource.type(), date, start, end, purpose, attendees, notes,
                status, null, false, "");
        reservations.add(0, created);
        if (resource.requiresApproval()) {
            approvals.add(0, new ApprovalItem("A-" + (++nextApproval), created.id(), user.name(), user.universityId(),
                    user.role(), user.email(), resource.name(), resource.type(), resource.building(), date, start, end,
                    purpose, attendees, resource.requiresSafetyTraining(),
                    !resource.requiresSafetyTraining() || user.hasValidTraining("Laboratory Safety"),
                    1, resource.requiresSafetyTraining() ? 2 : 1,
                    resource.requiresSafetyTraining() ? "Safety review" : "Facility manager",
                    ApprovalState.PENDING, LocalDateTime.now(),
                    List.of("Request submitted by " + user.name() + " · " + Formats.dateTime(LocalDateTime.now()))));
        }
        addNotification(status == ReservationStatus.CONFIRMED ? "Reservation confirmed" : "Reservation submitted",
                resource.name() + " on " + Formats.SHORT_DATE.format(date) + " (" + Formats.range(start, end) + ")"
                        + (status == ReservationStatus.CONFIRMED ? " is confirmed." : " is waiting for approval."),
                NotificationCategory.RESERVATION);
        addActivity(user.name() + " reserved " + resource.name(), "calendar", BadgeKind.PRIMARY);
        return created;
    }

    public void updateReservation(ReservationItem updated) {
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).id().equals(updated.id())) {
                reservations.set(i, updated);
                return;
            }
        }
    }

    public void cancelReservation(String id) {
        findReservation(id).ifPresent(r -> {
            updateReservation(r.withStatus(ReservationStatus.CANCELLED));
            addNotification("Reservation cancelled", r.resourceName() + " on " + Formats.SHORT_DATE.format(r.date())
                    + " was cancelled.", NotificationCategory.RESERVATION);
            addActivity(r.requesterName() + " cancelled " + r.resourceName(), "x-circle", BadgeKind.DANGER);
        });
    }

    public void checkIn(String id) {
        findReservation(id).ifPresent(r -> {
            updateReservation(r.withCheckIn(LocalTime.now().withSecond(0).withNano(0)));
            addActivity(r.requesterName() + " checked in to " + r.resourceName(), "log-in", BadgeKind.SUCCESS);
        });
    }

    public void markNoShow(String id) {
        findReservation(id).ifPresent(r -> {
            updateReservation(r.withNoShow());
            addNotification("No-show recorded", r.requesterName() + " did not check in to " + r.resourceName()
                    + ". The slot was released.", NotificationCategory.CHECK_IN);
            addActivity("No-show recorded for " + r.requesterName(), "alert", BadgeKind.WARNING);
        });
    }

    // ------------------------------------------------------------------ approvals  (→ Approvals module)

    public void decide(String approvalId, ApprovalState state, String actor, String note) {
        for (int i = 0; i < approvals.size(); i++) {
            ApprovalItem a = approvals.get(i);
            if (!a.id().equals(approvalId)) {
                continue;
            }
            boolean approved = state == ApprovalState.APPROVED;
            String line = (approved ? "Approved" : "Rejected") + " by " + actor + " · "
                    + Formats.dateTime(LocalDateTime.now()) + (note == null || note.isBlank() ? "" : " – " + note);
            approvals.set(i, a.withDecision(state, line));
            findReservation(a.reservationId()).ifPresent(r -> updateReservation(
                    r.withStatus(approved ? ReservationStatus.APPROVED : ReservationStatus.REJECTED, note)));
            addNotification(approved ? "Reservation approved" : "Reservation rejected",
                    a.resourceName() + " for " + a.requesterName() + (approved ? " was approved." : " was rejected."),
                    NotificationCategory.APPROVAL);
            addActivity(a.resourceName() + " request " + (approved ? "approved" : "rejected") + " by " + actor,
                    approved ? "check-circle" : "x-circle", approved ? BadgeKind.SUCCESS : BadgeKind.DANGER);
            return;
        }
    }

    // ------------------------------------------------------------------ waitlist  (→ Waitlist module)

    public void joinWaitlist(String id) {
        replaceWaitlist(id, true);
    }

    public void leaveWaitlist(String id) {
        replaceWaitlist(id, false);
    }

    private void replaceWaitlist(String id, boolean join) {
        for (int i = 0; i < waitlist.size(); i++) {
            WaitlistItem w = waitlist.get(i);
            if (w.id().equals(id)) {
                waitlist.set(i, w.withJoined(join));
                addNotification(join ? "Joined waitlist" : "Left waitlist", w.resourceName() + " · " + w.slotLabel(),
                        NotificationCategory.WAITLIST);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ notifications  (→ Notifications module)

    public void addNotification(String title, String message, NotificationCategory category) {
        notifications.add(0, new NotificationItem("N-" + (++nextNotification), title, message, category,
                LocalDateTime.now(), false));
    }

    public void setNotificationRead(String id, boolean read) {
        for (int i = 0; i < notifications.size(); i++) {
            if (notifications.get(i).id().equals(id)) {
                notifications.set(i, notifications.get(i).withRead(read));
                return;
            }
        }
    }

    public void markAllNotificationsRead() {
        for (int i = 0; i < notifications.size(); i++) {
            if (!notifications.get(i).read()) {
                notifications.set(i, notifications.get(i).withRead(true));
            }
        }
    }

    public void clearNotifications() {
        notifications.clear();
    }

    // ------------------------------------------------------------------ users  (→ Accounts module)

    public UserItem addUser(String name, String email, String universityId, Role role) {
        UserItem created = new UserItem("u-" + (++nextUser), universityId, name, email, "", role, UserStatus.ACTIVE,
                List.of());
        users.add(0, created);
        return created;
    }

    public void updateUser(UserItem updated) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).id().equals(updated.id())) {
                users.set(i, updated);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ activity feed

    public void addActivity(String text, String icon, BadgeKind tone) {
        activity.add(0, new ActivityItem(text, LocalDateTime.now(), icon, tone));
        while (activity.size() > 12) {
            activity.remove(activity.size() - 1);
        }
    }

    // ================================================================== seed data

    private static LocalDate day(int offset) {
        return LocalDate.now().plusDays(offset);
    }

    private static LocalTime t(int hour) {
        return LocalTime.of(hour, 0);
    }

    private void seed() {
        nextResource = 600;
        nextReservation = 1100;
        nextApproval = 510;
        nextNotification = 100;
        nextUser = 200;
        seedUsers();
        seedResources();
        seedReservations();
        seedApprovals();
        seedWaitlist();
        seedNotifications();
        seedActivity();
    }

    private void seedUsers() {
        TrainingRecord safety = new TrainingRecord("Laboratory Safety", true, "Valid until 15 Mar 2027");
        TrainingRecord safetyExpired = new TrainingRecord("Laboratory Safety", false, "Expired 02 Sep 2026 – renewal required");
        TrainingRecord equipment = new TrainingRecord("Equipment Handling", true, "Valid until 30 Jun 2027");
        TrainingRecord firstAid = new TrainingRecord("First Aid Basics", true, "Valid until 12 Jan 2028");
        TrainingRecord printer = new TrainingRecord("3D Printer Certification", false, "Not completed");

        users.add(new UserItem("u-student", "S-2024-1182", "Bahgat Saber", "bahgat.saber@campushub.edu", "+20 100 214 5531",
                Role.STUDENT, UserStatus.ACTIVE, List.of(safetyExpired, equipment, printer)));
        users.add(new UserItem("u-ta", "TA-2022-0457", "Tamer Elgayar", "tamer.elgayar@campushub.edu", "+20 101 882 7710",
                Role.TEACHING_ASSISTANT, UserStatus.ACTIVE, List.of(safety, equipment)));
        users.add(new UserItem("u-faculty", "F-1009", "Dr. Diaa Elawady", "diaa.elawady@campushub.edu", "+20 102 410 9984",
                Role.FACULTY, UserStatus.ACTIVE, List.of(safety, equipment, firstAid)));
        users.add(new UserItem("u-staff", "ST-3301", "Momen Eldeeb", "momen.eldeeb@campushub.edu", "+20 106 773 2048",
                Role.STAFF, UserStatus.ACTIVE, List.of(equipment, firstAid)));
        users.add(new UserItem("u-admin", "AD-0001", "Nawal Elsaadawy", "nawal.elsaadawy@campushub.edu", "+20 109 004 1127",
                Role.ADMINISTRATOR, UserStatus.ACTIVE, List.of(safety, equipment, firstAid)));
        users.add(new UserItem("u-102", "S-2023-0745", "Obama Elmasry", "obama.elmasry@campushub.edu", "",
                Role.STUDENT, UserStatus.ACTIVE, List.of(safety, equipment)));
    }

    private ResourceItem resource(String id, String name, ResourceType type, String building, String location, int capacity,
                                  String description, List<String> features, boolean accessible, int opens, int closes,
                                  String owner, boolean approval, boolean safety, ResourceStatus status) {
        return new ResourceItem(id, name, type, building, location, capacity, description, features, accessible,
                t(opens), t(closes), owner, approval, safety, status, null, null, "");
    }

    private void seedResources() {
        resources.add(resource("R-101", "Study Room A1", ResourceType.STUDY_ROOM, "Central Library", "Floor 1 · Room 101", 6,
                "Bright group study room with a large table, ideal for project meetings and exam revision.",
                List.of("Whiteboard", "Power outlets", "Wi-Fi"), true, 8, 22, "Library Services", false, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-102", "Study Room A2", ResourceType.STUDY_ROOM, "Central Library", "Floor 1 · Room 102", 4,
                "Compact room for small teams. Quiet zone rules apply.",
                List.of("Power outlets", "Wi-Fi"), true, 8, 22, "Library Services", false, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-103", "Study Room B3", ResourceType.STUDY_ROOM, "Central Library", "Floor 2 · Room 203", 8,
                "Larger study room with a wall-mounted display for presentations and group work.",
                List.of("Projector", "Whiteboard", "Power outlets", "Wi-Fi"), true, 8, 22, "Library Services", false, false, ResourceStatus.IN_USE));
        resources.add(resource("R-104", "Quiet Pod 7", ResourceType.STUDY_ROOM, "Central Library", "Floor 3 · Pod 7", 2,
                "Sound-insulated pod for focused individual or pair study.",
                List.of("Power outlets", "Wi-Fi"), false, 8, 22, "Library Services", false, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-201", "Chemistry Lab 2", ResourceType.LABORATORY, "Science Building", "Floor 2 · Lab 204", 24,
                "Teaching laboratory equipped for wet-chemistry experiments. Completed safety training is mandatory.",
                List.of("Fume hoods", "Safety showers", "Gas lines", "Projector"), true, 9, 17, "Dept. of Chemistry", true, true, ResourceStatus.AVAILABLE));
        resources.add(resource("R-202", "Physics Lab 1", ResourceType.LABORATORY, "Science Building", "Floor 1 · Lab 112", 20,
                "General physics laboratory with optics benches and measurement instruments.",
                List.of("Optics benches", "Oscilloscopes", "Power outlets"), true, 9, 17, "Dept. of Physics", true, true, ResourceStatus.AVAILABLE));
        resources.add(resource("R-203", "Computer Lab C3", ResourceType.LABORATORY, "Engineering Building", "Floor 3 · Room 310", 30,
                "30 workstations with dual monitors and engineering software.",
                List.of("30 workstations", "Dual monitors", "Projector", "Wi-Fi"), true, 8, 20, "Dept. of Computer Eng.", true, false, ResourceStatus.AVAILABLE));
        ResourceItem electronics = resource("R-204", "Electronics Lab", ResourceType.LABORATORY, "Engineering Building", "Floor 1 · Lab 105", 16,
                "Circuit prototyping lab with soldering stations and signal analyzers.",
                List.of("Soldering stations", "Oscilloscopes", "Power outlets"), false, 9, 17, "Dept. of Electrical Eng.", true, true, ResourceStatus.MAINTENANCE);
        resources.add(new ResourceItem(electronics.id(), electronics.name(), electronics.type(), electronics.building(),
                electronics.location(), electronics.capacity(), electronics.description(), electronics.features(),
                electronics.accessible(), electronics.opensAt(), electronics.closesAt(), electronics.owner(),
                electronics.requiresApproval(), electronics.requiresSafetyTraining(), ResourceStatus.MAINTENANCE,
                day(-1), day(3), "Oscilloscope calibration"));
        resources.add(resource("R-301", "Meeting Room M1", ResourceType.MEETING_ROOM, "Administration Building", "Floor 3 · Room 301", 12,
                "Modern meeting room with video-conferencing equipment.",
                List.of("Video conferencing", "Projector", "Whiteboard", "Wi-Fi"), true, 8, 18, "Facilities Office", false, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-302", "Board Room", ResourceType.MEETING_ROOM, "Administration Building", "Floor 4 · Room 401", 20,
                "Executive boardroom for committee meetings and visitors. Requires approval.",
                List.of("Video conferencing", "Projector", "Catering access"), true, 8, 18, "Facilities Office", true, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-303", "Meeting Room M4", ResourceType.MEETING_ROOM, "Administration Building", "Floor 3 · Room 304", 8,
                "Small meeting room for team stand-ups and interviews.",
                List.of("Whiteboard", "Wi-Fi"), true, 8, 18, "Facilities Office", false, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-401", "Lecture Hall L1", ResourceType.LECTURE_ROOM, "Main Hall", "Ground floor · Hall 1", 150,
                "Tiered lecture hall with recording and hybrid-teaching support.",
                List.of("Projector", "Microphone system", "Lecture recording", "Wi-Fi"), true, 8, 20, "Registrar's Office", true, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-402", "Lecture Room 204", ResourceType.LECTURE_ROOM, "Humanities Building", "Floor 2 · Room 204", 60,
                "Flat-floor classroom for seminars and tutorials.",
                List.of("Projector", "Whiteboard", "Wi-Fi"), true, 8, 20, "Registrar's Office", false, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-501", "Portable Projector #3", ResourceType.EQUIPMENT, "Media Center", "Equipment desk", 1,
                "Portable full-HD projector with HDMI and wireless casting. Pick-up at the Media Center desk.",
                List.of("HDMI", "Wireless casting", "Carry case"), true, 8, 17, "Media Center", false, false, ResourceStatus.AVAILABLE));
        resources.add(resource("R-502", "3D Printer Station", ResourceType.EQUIPMENT, "Engineering Building", "Makerspace · Bay 2", 1,
                "FDM 3D printer workstation. Certification and approval are required before use.",
                List.of("Filament included", "Slicer workstation"), false, 9, 17, "Makerspace", true, true, ResourceStatus.AVAILABLE));
        resources.add(resource("R-503", "DSLR Camera Kit", ResourceType.EQUIPMENT, "Media Center", "Equipment desk", 2,
                "Camera kits with tripod, lenses and memory cards for projects and events.",
                List.of("Tripod", "Extra lenses", "Memory cards"), true, 8, 17, "Media Center", false, false, ResourceStatus.IN_USE));
        resources.add(resource("R-504", "Laptop Cart", ResourceType.EQUIPMENT, "Engineering Building", "Storage room 12", 20,
                "Mobile cart with 20 laptops for classroom use.",
                List.of("20 laptops", "Charging cart", "Wi-Fi"), true, 8, 18, "IT Services", false, false, ResourceStatus.AVAILABLE));
    }

    private void res(String id, String userId, String resourceId, int dayOffset, int startHour, int endHour,
                     String purpose, int attendees, ReservationStatus status) {
        UserItem u = findUser(userId).orElseThrow();
        ResourceItem r = findResource(resourceId).orElseThrow();
        reservations.add(new ReservationItem(id, u.id(), u.name(), r.id(), r.name(), r.type(), day(dayOffset),
                t(startHour), t(endHour), purpose, attendees, "", status, null, false, ""));
    }

    private void seedReservations() {
        // Bahgat Saber (Student) – the default demo user
        res("RES-1001", "u-student", "R-101", 1, 10, 12, "Group study – Data Structures", 5, ReservationStatus.CONFIRMED);
        res("RES-1002", "u-student", "R-201", 3, 13, 16, "Titration experiment for Chem 201", 8, ReservationStatus.PENDING);
        res("RES-1003", "u-student", "R-301", 6, 15, 16, "Capstone project sync", 6, ReservationStatus.APPROVED);
        res("RES-1004", "u-student", "R-103", 0, 14, 16, "Presentation rehearsal", 6, ReservationStatus.CONFIRMED);
        res("RES-1005", "u-student", "R-102", 0, 9, 10, "Quiz preparation", 4, ReservationStatus.CONFIRMED);
        res("RES-1006", "u-student", "R-102", -3, 9, 11, "Study session", 4, ReservationStatus.COMPLETED);
        res("RES-1007", "u-student", "R-501", -7, 11, 12, "Club event rehearsal", 1, ReservationStatus.COMPLETED);
        res("RES-1008", "u-student", "R-101", -10, 16, 18, "Group assignment", 5, ReservationStatus.CANCELLED);
        res("RES-1009", "u-student", "R-202", -14, 10, 13, "Optics experiment", 6, ReservationStatus.REJECTED);
        res("RES-1010", "u-student", "R-104", -5, 18, 20, "Thesis writing", 1, ReservationStatus.EXPIRED);
        // others
        res("RES-1011", "u-ta", "R-402", 4, 10, 12, "Tutorial session – Algorithms", 40, ReservationStatus.PENDING);
        res("RES-1012", "u-102", "R-502", 2, 9, 12, "Prototype enclosure print", 1, ReservationStatus.PENDING);
        res("RES-1013", "u-102", "R-302", 5, 13, 15, "Student council meeting", 14, ReservationStatus.PENDING);
        res("RES-1014", "u-ta", "R-202", 2, 13, 16, "Lab demonstration", 12, ReservationStatus.APPROVED);
        res("RES-1015", "u-102", "R-401", 7, 9, 11, "Guest lecture rehearsal", 30, ReservationStatus.REJECTED);
        res("RES-1016", "u-ta", "R-203", 2, 14, 16, "Programming lab tutorial", 25, ReservationStatus.CONFIRMED);
        res("RES-1017", "u-ta", "R-103", -2, 10, 12, "Office hours", 5, ReservationStatus.COMPLETED);
        res("RES-1018", "u-faculty", "R-401", 1, 9, 11, "Lecture – Organic Chemistry", 120, ReservationStatus.CONFIRMED);
        res("RES-1019", "u-faculty", "R-201", 2, 9, 12, "Practical session", 20, ReservationStatus.CONFIRMED);
        res("RES-1020", "u-faculty", "R-302", 5, 10, 12, "Department board", 12, ReservationStatus.CONFIRMED);
        res("RES-1021", "u-faculty", "R-402", -4, 11, 13, "Seminar", 35, ReservationStatus.COMPLETED);
        res("RES-1022", "u-staff", "R-303", 0, 11, 12, "Interview panel", 4, ReservationStatus.CONFIRMED);
        res("RES-1023", "u-staff", "R-301", 3, 9, 10, "Facilities briefing", 8, ReservationStatus.CONFIRMED);
        res("RES-1024", "u-staff", "R-504", -1, 9, 12, "Orientation week setup", 1, ReservationStatus.COMPLETED);
        res("RES-1025", "u-admin", "R-302", 1, 14, 16, "Budget committee", 10, ReservationStatus.CONFIRMED);
        res("RES-1026", "u-admin", "R-301", -1, 10, 11, "Accreditation review", 8, ReservationStatus.COMPLETED);
        res("RES-1027", "u-102", "R-101", 0, 12, 14, "Study group", 5, ReservationStatus.CONFIRMED);
        res("RES-1028", "u-102", "R-203", 0, 10, 12, "Coding workshop", 20, ReservationStatus.CONFIRMED);
        res("RES-1029", "u-102", "R-103", 0, 8, 10, "Team meeting", 4, ReservationStatus.CONFIRMED);
        res("RES-1030", "u-staff", "R-402", 0, 13, 15, "Orientation session", 45, ReservationStatus.CONFIRMED);
        res("RES-1031", "u-102", "R-101", -6, 10, 12, "Revision", 3, ReservationStatus.CANCELLED);
        res("RES-1032", "u-102", "R-104", -4, 15, 16, "Reading", 1, ReservationStatus.EXPIRED);
        res("RES-1033", "u-102", "R-303", -8, 14, 15, "Club planning", 6, ReservationStatus.CANCELLED);
        res("RES-1034", "u-102", "R-102", -9, 12, 14, "Study", 3, ReservationStatus.EXPIRED);

        // check-in state for today's reservations
        setCheckIn("RES-1005", t(8).plusMinutes(55));   // Bahgat, already checked in
        setCheckIn("RES-1028", t(9).plusMinutes(58));
        setCheckIn("RES-1029", t(8).plusMinutes(4));
        // sample no-shows
        markSeedNoShow("RES-1010");
        markSeedNoShow("RES-1032");
        markSeedNoShow("RES-1034");
    }

    private void setCheckIn(String id, LocalTime time) {
        findReservation(id).ifPresent(r -> updateReservation(r.withCheckIn(time)));
    }

    private void markSeedNoShow(String id) {
        findReservation(id).ifPresent(r -> updateReservation(r.withNoShow()));
    }

    private void approval(String id, String reservationId, boolean safetyRequired, int stage, int total, String stageName,
                          ApprovalState state, List<String> history) {
        ReservationItem r = findReservation(reservationId).orElseThrow();
        UserItem u = findUser(r.userId()).orElseThrow();
        boolean trained = !safetyRequired || u.hasValidTraining("Laboratory Safety");
        String building = findResource(r.resourceId()).map(ResourceItem::building).orElse("–");
        approvals.add(new ApprovalItem(id, reservationId, u.name(), u.universityId(), u.role(), u.email(), r.resourceName(),
                r.resourceType(), building, r.date(), r.start(), r.end(), r.purpose(), r.attendees(), safetyRequired, trained,
                stage, total, stageName, state, LocalDateTime.now().minusHours(Math.abs(id.hashCode()) % 30 + 2), history));
    }

    private void seedApprovals() {
        approval("A-501", "RES-1002", true, 1, 2, "Safety review", ApprovalState.PENDING,
                List.of("Request submitted by Bahgat Saber · 2 days ago",
                        "Automated check: Laboratory Safety training EXPIRED",
                        "Assigned to Dr. Diaa Elawady (laboratory supervisor)"));
        approval("A-502", "RES-1011", false, 1, 1, "Facility manager", ApprovalState.PENDING,
                List.of("Request submitted by Tamer Elgayar · yesterday"));
        approval("A-503", "RES-1012", true, 2, 2, "Facilities review", ApprovalState.PENDING,
                List.of("Request submitted by Obama Elmasry · 3 days ago",
                        "Stage 1 (Safety review) approved by Dr. Diaa Elawady",
                        "Waiting for facilities review"));
        approval("A-504", "RES-1013", false, 1, 1, "Facility manager", ApprovalState.PENDING,
                List.of("Request submitted by Obama Elmasry · 5 hours ago"));
        approval("A-505", "RES-1014", true, 2, 2, "Facilities review", ApprovalState.APPROVED,
                List.of("Request submitted by Tamer Elgayar · 4 days ago",
                        "Stage 1 (Safety review) approved by Dr. Diaa Elawady",
                        "Stage 2 (Facilities review) approved by Nawal Elsaadawy"));
        approval("A-506", "RES-1015", false, 1, 1, "Facility manager", ApprovalState.REJECTED,
                List.of("Request submitted by Obama Elmasry · 6 days ago",
                        "Rejected by Nawal Elsaadawy – Lecture Hall reserved for registration week"));
    }

    private void seedWaitlist() {
        waitlist.add(new WaitlistItem("W-1", "R-103", "Study Room B3", ResourceType.STUDY_ROOM, day(1), t(10), t(12), true, 2, 4, false));
        waitlist.add(new WaitlistItem("W-2", "R-201", "Chemistry Lab 2", ResourceType.LABORATORY, day(4), t(9), t(12), true, 1, 3, true));
        waitlist.add(new WaitlistItem("W-3", "R-301", "Meeting Room M1", ResourceType.MEETING_ROOM, day(2), t(14), t(15), false, 0, 3, false));
        waitlist.add(new WaitlistItem("W-4", "R-203", "Computer Lab C3", ResourceType.LABORATORY, day(3), t(13), t(15), false, 0, 5, false));
        waitlist.add(new WaitlistItem("W-5", "R-401", "Lecture Hall L1", ResourceType.LECTURE_ROOM, day(5), t(9), t(11), false, 0, 1, false));
        waitlist.add(new WaitlistItem("W-6", "R-503", "DSLR Camera Kit", ResourceType.EQUIPMENT, day(1), t(11), t(14), false, 0, 2, false));
    }

    private void addSeedNotification(String title, String message, NotificationCategory category, int minutesAgo, boolean read) {
        notifications.add(new NotificationItem("N-" + (++nextNotification), title, message, category,
                LocalDateTime.now().minusMinutes(minutesAgo), read));
    }

    private void seedNotifications() {
        addSeedNotification("A waitlist slot is available", "Chemistry Lab 2 opened up on " + Formats.SHORT_DATE.format(day(4))
                + " (09:00 – 12:00). You are first in the queue.", NotificationCategory.WAITLIST, 12, false);
        addSeedNotification("Check-in reminder", "Your reservation for Study Room B3 starts at 14:00. Check-in opens 15 minutes before.",
                NotificationCategory.CHECK_IN, 45, false);
        addSeedNotification("Reservation pending approval", "Chemistry Lab 2 on " + Formats.SHORT_DATE.format(day(3))
                + " is waiting for the safety review.", NotificationCategory.APPROVAL, 150, false);
        addSeedNotification("Reservation approved", "Meeting Room M1 on " + Formats.SHORT_DATE.format(day(6))
                + " was approved by Facilities Office.", NotificationCategory.APPROVAL, 60 * 20, true);
        addSeedNotification("Reservation confirmed", "Study Room A1 on " + Formats.SHORT_DATE.format(day(1))
                + " (10:00 – 12:00) is confirmed.", NotificationCategory.RESERVATION, 60 * 26, true);
        addSeedNotification("Training expiring", "Your Laboratory Safety certificate expired. Renew it to book laboratories.",
                NotificationCategory.SYSTEM, 60 * 50, false);
        addSeedNotification("Reservation rejected", "Physics Lab 1 request was rejected: safety training required.",
                NotificationCategory.APPROVAL, 60 * 24 * 14, true);
        addSeedNotification("Welcome to CampusHub", "Search, reserve and manage campus facilities from one place.",
                NotificationCategory.SYSTEM, 60 * 24 * 30, true);
    }

    private void seedActivity() {
        LocalDateTime now = LocalDateTime.now();
        activity.add(new ActivityItem("Study Room A2 reservation completed", now.minusHours(26), "check-circle", BadgeKind.SUCCESS));
        activity.add(new ActivityItem("Meeting Room M1 request approved", now.minusHours(20), "check-circle", BadgeKind.INFO));
        activity.add(new ActivityItem("Study Room A1 reserved for tomorrow", now.minusHours(18), "calendar", BadgeKind.PRIMARY));
        activity.add(new ActivityItem("Joined the waitlist for Study Room B3", now.minusHours(9), "list", BadgeKind.INFO));
        activity.add(new ActivityItem("Chemistry Lab 2 request submitted", now.minusHours(3), "clock", BadgeKind.WARNING));
        activity.add(new ActivityItem("Checked in to Study Room A2", now.minusMinutes(70), "log-in", BadgeKind.SUCCESS));
        activity.sort((a, b) -> b.time().compareTo(a.time()));
    }
}
