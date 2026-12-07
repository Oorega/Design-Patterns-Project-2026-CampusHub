package com.campushub.presentation.data;

import com.campushub.database.DatabaseConnection;
import com.campushub.approval.ApprovalContext;
import com.campushub.approval.ApprovalPlan;
import com.campushub.approval.ApprovalPlanner;
import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.viewmodel.*;
import com.campushub.services.PasswordHasher;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * All database access for the GUI. Reads map rows to the view-model records; writes run inside one transaction so a
 * reservation, its resource link, approval request and notification are stored together or not at all.
 * Business rules (opening hours, maintenance, conflicts, booking limits, safety training) are enforced here, not in
 * the screens.
 */
public final class CampusRepository {

    public static final String DEFAULT_PASSWORD = "campus123";
    private static final int LAB_BUFFER_MINUTES = 15;
    private static final String SAFETY_TRAINING = "Laboratory Safety";
    /** Check-in window, same values as the waitlist module's CheckInService. */
    static final int CHECK_IN_EARLY_MINUTES = 10;
    static final int CHECK_IN_GRACE_MINUTES = 15;
    private final ApprovalPlanner planner = new ApprovalPlanner();

    @FunctionalInterface
    private interface Work<T> {
        T run(Connection c) throws SQLException;
    }

    private <T> T tx(Work<T> work) {
        try (Connection c = DatabaseConnection.getInstance().getConnection()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataException(e);
        }
    }

    private <T> Result<T> attempt(Work<Result<T>> work) {
        try {
            Result<T> r = tx(work);
            return r;
        } catch (DataException e) {
            String m = e.getMessage() == null ? "Database error" : e.getMessage();
            if (m.contains("UNIQUE")) {
                return Result.fail("That email or university ID is already in use.");
            }
            return Result.fail("Database error: " + m);
        }
    }

    public static final class DataException extends RuntimeException {
        public DataException(SQLException cause) {
            super(cause.getMessage(), cause);
        }
    }

    // ------------------------------------------------------------------ users / auth

    public Optional<UserItem> authenticate(String idOrEmail, String password) {
        return tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT user_id, password_hash, account_status FROM users WHERE lower(email)=lower(?) OR lower(university_id)=lower(?)")) {
                ps.setString(1, idOrEmail.trim());
                ps.setString(2, idOrEmail.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && PasswordHasher.verify(password, rs.getString("password_hash"))) {
                        return findUser(c, rs.getInt("user_id"));
                    }
                }
            }
            return Optional.<UserItem>empty();
        });
    }

    public boolean isSuspended(String idOrEmail) {
        return tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT account_status FROM users WHERE lower(email)=lower(?) OR lower(university_id)=lower(?)")) {
                ps.setString(1, idOrEmail.trim());
                ps.setString(2, idOrEmail.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && "SUSPENDED".equals(rs.getString(1));
                }
            }
        });
    }

    public List<UserItem> loadUsers() {
        return tx(c -> {
            List<UserItem> list = new ArrayList<>();
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT user_id FROM users ORDER BY user_id")) {
                List<Integer> ids = new ArrayList<>();
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
                for (int id : ids) {
                    findUser(c, id).ifPresent(list::add);
                }
            }
            return list;
        });
    }

    private Optional<UserItem> findUser(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT u.user_id, u.name, u.email, u.university_id, u.phone_number, u.user_type, u.account_status, e.role "
                        + "FROM users u LEFT JOIN user_ext e ON e.user_id=u.user_id WHERE u.user_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new UserItem(String.valueOf(id), nz(rs.getString("university_id")), rs.getString("name"),
                        rs.getString("email"), nz(rs.getString("phone_number")), roleOf(rs.getString("user_type"), rs.getString("role")),
                        "SUSPENDED".equals(rs.getString("account_status")) ? UserStatus.INACTIVE : UserStatus.ACTIVE,
                        trainings(c, id)));
            }
        }
    }

    private List<TrainingRecord> trainings(Connection c, int userId) throws SQLException {
        List<TrainingRecord> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT p.prerequisite_name, up.status, up.expiry_date FROM user_prerequisites up "
                        + "JOIN prerequisites p ON p.prerequisite_id=up.prerequisite_id WHERE up.user_id=? ORDER BY p.prerequisite_name")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String expiry = rs.getString(3);
                    boolean notExpired = expiry == null || !LocalDate.parse(expiry).isBefore(LocalDate.now());
                    boolean valid = "COMPLETED".equals(rs.getString(2)) && notExpired;
                    String detail = valid ? (expiry == null ? "Completed" : "Valid until " + expiry)
                            : "COMPLETED".equals(rs.getString(2)) ? "Expired " + expiry + " – renewal required" : "Not completed";
                    list.add(new TrainingRecord(rs.getString(1), valid, detail));
                }
            }
        }
        return list;
    }

    static Role roleOf(String userType, String ext) {
        if (ext != null) {
            try {
                return Role.valueOf(ext);
            } catch (IllegalArgumentException ignored) {
                // fall through to the user_type column
            }
        }
        return switch (userType == null ? "" : userType) {
            case "ADMIN" -> Role.ADMINISTRATOR;
            case "STAFF" -> Role.STAFF;
            case "FACULTY" -> Role.FACULTY;
            default -> Role.STUDENT;
        };
    }

    static String userTypeOf(Role role) {
        return switch (role) {
            case ADMINISTRATOR -> "ADMIN";
            case STAFF -> "STAFF";
            case FACULTY -> "FACULTY";
            default -> "STUDENT";
        };
    }

    public Result<UserItem> addUser(String name, String email, String universityId, Role role) {
        return attempt(c -> {
            int id;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users (name,email,university_id,phone_number,password_hash,user_type) VALUES (?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, universityId.isBlank() ? null : universityId);
                ps.setString(4, "");
                ps.setString(5, PasswordHasher.hash(DEFAULT_PASSWORD));
                ps.setString(6, userTypeOf(role));
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            setRoleExt(c, id, role);
            activity(c, "Account created for " + name, "users", BadgeKind.PRIMARY);
            return Result.ok(findUser(c, id).orElseThrow());
        });
    }

    public Result<UserItem> updateUser(UserItem u) {
        return attempt(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE users SET name=?, email=?, university_id=?, phone_number=?, user_type=?, account_status=? WHERE user_id=?")) {
                ps.setString(1, u.name());
                ps.setString(2, u.email());
                ps.setString(3, u.universityId().isBlank() ? null : u.universityId());
                ps.setString(4, u.phone());
                ps.setString(5, userTypeOf(u.role()));
                ps.setString(6, u.status() == UserStatus.ACTIVE ? "ACTIVE" : "SUSPENDED");
                ps.setInt(7, Integer.parseInt(u.id()));
                ps.executeUpdate();
            }
            setRoleExt(c, Integer.parseInt(u.id()), u.role());
            return Result.ok(findUser(c, Integer.parseInt(u.id())).orElseThrow());
        });
    }

    public Result<Boolean> changePassword(String userId, String oldPassword, String newPassword) {
        return attempt(c -> {
            try (PreparedStatement ps = c.prepareStatement("SELECT password_hash FROM users WHERE user_id=?")) {
                ps.setInt(1, Integer.parseInt(userId));
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !PasswordHasher.verify(oldPassword, rs.getString(1))) {
                        return Result.<Boolean>fail("The current password is not correct.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash=? WHERE user_id=?")) {
                ps.setString(1, PasswordHasher.hash(newPassword));
                ps.setInt(2, Integer.parseInt(userId));
                ps.executeUpdate();
            }
            return Result.ok(true);
        });
    }

    private void setRoleExt(Connection c, int userId, Role role) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO user_ext (user_id, role) VALUES (?,?)")) {
            ps.setInt(1, userId);
            ps.setString(2, role.name());
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ resources

    public List<ResourceItem> loadResources() {
        return tx(c -> {
            Map<Integer, List<String>> features = new HashMap<>();
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(
                    "SELECT rf.resource_id, f.feature_name FROM resource_features rf JOIN features f ON f.feature_id=rf.feature_id ORDER BY f.feature_name")) {
                while (rs.next()) {
                    features.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>()).add(rs.getString(2));
                }
            }
            List<ResourceItem> list = new ArrayList<>();
            String sql = "SELECT r.resource_id, r.name, r.resource_type, b.name AS bname, b.opening_time, b.closing_time, "
                    + "x.category, x.location, x.capacity, x.description, x.owner, x.requires_approval, x.requires_safety, x.accessible, "
                    + "x.status, x.opens, x.closes, x.maint_from, x.maint_to, x.maint_note, "
                    + "rm.room_type, rm.floor, rm.capacity AS rcap, rm.description AS rdesc, rm.accessibility "
                    + "FROM resources r LEFT JOIN buildings b ON b.building_id=r.building_id "
                    + "LEFT JOIN resource_ext x ON x.resource_id=r.resource_id LEFT JOIN rooms rm ON rm.resource_id=r.resource_id "
                    + "ORDER BY r.resource_id DESC";
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(mapResource(rs, features));
                }
            }
            markInUse(c, list);
            return list;
        });
    }

    private ResourceItem mapResource(ResultSet rs, Map<Integer, List<String>> features) throws SQLException {
        int id = rs.getInt("resource_id");
        boolean equipment = "EQUIPMENT".equals(rs.getString("resource_type"));
        ResourceType type = parseType(rs.getString("category"), rs.getString("room_type"), equipment);
        int capacity = rs.getString("capacity") != null ? rs.getInt("capacity") : rs.getString("rcap") != null ? rs.getInt("rcap") : 1;
        String description = firstNonNull(rs.getString("description"), rs.getString("rdesc"), "");
        String location = rs.getString("location") != null ? rs.getString("location")
                : rs.getString("floor") != null ? "Floor " + rs.getString("floor") : "";
        LocalTime opens = parseTime(firstNonNull(rs.getString("opens"), rs.getString("opening_time"), "08:00"));
        LocalTime closes = parseTime(firstNonNull(rs.getString("closes"), rs.getString("closing_time"), "18:00"));
        boolean accessible = rs.getString("accessible") != null ? rs.getInt("accessible") == 1 : rs.getInt("accessibility") == 1;
        ResourceStatus status = "MAINTENANCE".equals(rs.getString("status")) ? ResourceStatus.MAINTENANCE : ResourceStatus.AVAILABLE;
        LocalDate from = rs.getString("maint_from") == null ? null : LocalDate.parse(rs.getString("maint_from"));
        LocalDate to = rs.getString("maint_to") == null ? null : LocalDate.parse(rs.getString("maint_to"));
        return new ResourceItem(String.valueOf(id), rs.getString("name"), type, nz(rs.getString("bname")), location, capacity,
                description, List.copyOf(features.getOrDefault(id, List.of())), accessible, opens, closes,
                nz(rs.getString("owner")), rs.getInt("requires_approval") == 1, rs.getInt("requires_safety") == 1, status,
                from, to, nz(rs.getString("maint_note")));
    }

    private void markInUse(Connection c, List<ResourceItem> list) throws SQLException {
        Set<String> busy = new HashSet<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT DISTINCT rr.resource_id FROM reservations rv JOIN reservation_resources rr ON rr.reservation_id=rv.reservation_id "
                        + "WHERE rv.status IN ('APPROVED','CHECKED_IN') AND rv.start_time<=? AND rv.end_time>?")) {
            String now = LocalDateTime.now().withNano(0).toString();
            ps.setString(1, now);
            ps.setString(2, now);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    busy.add(String.valueOf(rs.getInt(1)));
                }
            }
        }
        for (int i = 0; i < list.size(); i++) {
            ResourceItem r = list.get(i);
            if (r.status() == ResourceStatus.AVAILABLE && busy.contains(r.id())) {
                list.set(i, r.withStatus(ResourceStatus.IN_USE));
            }
        }
    }

    private static ResourceType parseType(String category, String roomType, boolean equipment) {
        if (category != null) {
            try {
                return ResourceType.valueOf(category);
            } catch (IllegalArgumentException ignored) {
                // use the free-text room type below
            }
        }
        if (equipment) {
            return ResourceType.EQUIPMENT;
        }
        String t = roomType == null ? "" : roomType.toLowerCase(Locale.ROOT);
        if (t.contains("lab")) {
            return ResourceType.LABORATORY;
        }
        if (t.contains("lecture") || t.contains("class")) {
            return ResourceType.LECTURE_ROOM;
        }
        if (t.contains("study")) {
            return ResourceType.STUDY_ROOM;
        }
        return ResourceType.MEETING_ROOM;
    }

    public Result<ResourceItem> saveResource(ResourceItem r) {
        return attempt(c -> {
            boolean isNew = r.id() == null || !r.id().matches("\\d+");
            Integer buildingId = r.building().isBlank() ? null : buildingId(c, r.building(), r.opensAt(), r.closesAt());
            int id;
            boolean equipment = r.type() == ResourceType.EQUIPMENT;
            if (isNew) {
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO resources (name,resource_type,building_id) VALUES (?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, r.name());
                    ps.setString(2, equipment ? "EQUIPMENT" : "ROOM");
                    ps.setObject(3, buildingId);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
            } else {
                id = Integer.parseInt(r.id());
                try (PreparedStatement ps = c.prepareStatement("UPDATE resources SET name=?, resource_type=?, building_id=? WHERE resource_id=?")) {
                    ps.setString(1, r.name());
                    ps.setString(2, equipment ? "EQUIPMENT" : "ROOM");
                    ps.setObject(3, buildingId);
                    ps.setInt(4, id);
                    ps.executeUpdate();
                }
                exec(c, "DELETE FROM rooms WHERE resource_id=?", id);
                exec(c, "DELETE FROM equipment WHERE resource_id=?", id);
            }
            if (equipment) {
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO equipment (resource_id,equipment_type,description) VALUES (?,?,?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, "Equipment");
                    ps.setString(3, r.description());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO rooms (resource_id,room_type,floor,capacity,description,accessibility) VALUES (?,?,?,?,?,?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, r.type().label());
                    ps.setObject(3, null);
                    ps.setInt(4, r.capacity());
                    ps.setString(5, r.description());
                    ps.setInt(6, r.accessible() ? 1 : 0);
                    ps.executeUpdate();
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT OR REPLACE INTO resource_ext (resource_id,category,location,capacity,description,owner,requires_approval,"
                            + "requires_safety,accessible,status,opens,closes,maint_from,maint_to,maint_note) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)")) {
                ps.setInt(1, id);
                ps.setString(2, r.type().name());
                ps.setString(3, r.location());
                ps.setInt(4, r.capacity());
                ps.setString(5, r.description());
                ps.setString(6, r.owner());
                ps.setInt(7, r.requiresApproval() ? 1 : 0);
                ps.setInt(8, r.requiresSafetyTraining() ? 1 : 0);
                ps.setInt(9, r.accessible() ? 1 : 0);
                ps.setString(10, r.status() == ResourceStatus.MAINTENANCE ? "MAINTENANCE" : "AVAILABLE");
                ps.setString(11, r.opensAt().toString());
                ps.setString(12, r.closesAt().toString());
                ps.setString(13, r.maintenanceFrom() == null ? null : r.maintenanceFrom().toString());
                ps.setString(14, r.maintenanceTo() == null ? null : r.maintenanceTo().toString());
                ps.setString(15, r.maintenanceNote());
                ps.executeUpdate();
            }
            exec(c, "DELETE FROM resource_features WHERE resource_id=?", id);
            for (String feature : r.features()) {
                if (feature.isBlank()) {
                    continue;
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT OR IGNORE INTO features (feature_name) VALUES (?)")) {
                    ps.setString(1, feature.trim());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT OR IGNORE INTO resource_features (resource_id,feature_id) SELECT ?, feature_id FROM features WHERE feature_name=?")) {
                    ps.setInt(1, id);
                    ps.setString(2, feature.trim());
                    ps.executeUpdate();
                }
            }
            activity(c, "Resource “" + r.name() + "” was " + (isNew ? "added to the catalog" : "updated"),
                    isNew ? "building" : "edit", isNew ? BadgeKind.PRIMARY : BadgeKind.INFO);
            return Result.ok(r.withId(String.valueOf(id)));
        });
    }

    public Result<Boolean> deleteResource(String id) {
        return attempt(c -> {
            int rid = Integer.parseInt(id);
            try (PreparedStatement ps = c.prepareStatement("SELECT count(*) FROM reservation_resources WHERE resource_id=?")) {
                ps.setInt(1, rid);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        return Result.<Boolean>fail("This resource has reservations on record and cannot be deleted. "
                                + "Mark it as under maintenance instead.");
                    }
                }
            }
            String name = scalar(c, "SELECT name FROM resources WHERE resource_id=?", rid);
            exec(c, "DELETE FROM resources WHERE resource_id=?", rid);
            activity(c, "Resource “" + name + "” was removed", "trash", BadgeKind.DANGER);
            return Result.ok(true);
        });
    }

    private Integer buildingId(Connection c, String name, LocalTime open, LocalTime close) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT building_id FROM buildings WHERE name=?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO buildings (name,location,ownership,opening_time,closing_time) VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, name);
            ps.setString(3, "University");
            ps.setString(4, open.toString());
            ps.setString(5, close.toString());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ------------------------------------------------------------------ availability

    /** Real state of one hour: maintenance, closed, booked (existing reservation) or available. */
    public SlotAvailability slot(ResourceItem resource, LocalDate date, int hour) {
        if (isUnderMaintenance(resource, date)) {
            return SlotAvailability.MAINTENANCE;
        }
        if (hour < resource.opensAt().getHour() || hour >= resource.closesAt().getHour()) {
            return SlotAvailability.CLOSED;
        }
        LocalDateTime from = date.atTime(hour, 0);
        return tx(c -> hasConflict(c, resource, from, from.plusHours(1), null)) ? SlotAvailability.BOOKED : SlotAvailability.AVAILABLE;
    }

    public SlotAvailability window(ResourceItem resource, LocalDate date, LocalTime start, LocalTime end) {
        if (isUnderMaintenance(resource, date)) {
            return SlotAvailability.MAINTENANCE;
        }
        if (start.isBefore(resource.opensAt()) || end.isAfter(resource.closesAt())) {
            return SlotAvailability.CLOSED;
        }
        return tx(c -> hasConflict(c, resource, date.atTime(start), date.atTime(end), null)) ? SlotAvailability.BOOKED
                : SlotAvailability.AVAILABLE;
    }

    /** One query for all 24 hours of a day (used by the availability grid). */
    public Map<Integer, SlotAvailability> day(ResourceItem resource, LocalDate date) {
        Map<Integer, SlotAvailability> map = new LinkedHashMap<>();
        for (int h = 0; h < 24; h++) {
            map.put(h, slot(resource, date, h));
        }
        return map;
    }

    static boolean isUnderMaintenance(ResourceItem r, LocalDate date) {
        return r.status() == ResourceStatus.MAINTENANCE
                || (r.hasMaintenancePlanned() && !date.isBefore(r.maintenanceFrom()) && !date.isAfter(r.maintenanceTo()));
    }

    private boolean hasConflict(Connection c, ResourceItem resource, LocalDateTime start, LocalDateTime end, Integer ignoreReservation)
            throws SQLException {
        LocalDateTime bufferedEnd = resource.type() == ResourceType.LABORATORY ? end.plusMinutes(LAB_BUFFER_MINUTES) : end;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT rv.start_time, rv.end_time FROM reservations rv JOIN reservation_resources rr ON rr.reservation_id=rv.reservation_id "
                        + "WHERE rr.resource_id=? AND rv.status IN ('PENDING','APPROVED','CHECKED_IN') AND rv.reservation_id<>?")) {
            ps.setInt(1, Integer.parseInt(resource.id()));
            ps.setInt(2, ignoreReservation == null ? -1 : ignoreReservation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime s = LocalDateTime.parse(rs.getString(1));
                    LocalDateTime e = LocalDateTime.parse(rs.getString(2));
                    if (start.isBefore(e) && bufferedEnd.isAfter(s)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ reservations

    public List<ReservationItem> loadReservations(Map<String, ResourceItem> resources) {
        return tx(c -> {
            List<ReservationItem> list = new ArrayList<>();
            String sql = "SELECT rv.reservation_id, rv.user_id, u.name AS uname, rv.start_time, rv.end_time, rv.purpose, rv.status, "
                    + "(SELECT rr.resource_id FROM reservation_resources rr WHERE rr.reservation_id=rv.reservation_id LIMIT 1) AS resource_id, "
                    + "ci.check_in_time, ci.attendance_status, e.attendees, e.notes, e.approver_note, "
                    + "(SELECT count(*) FROM approval_requests a WHERE a.reservation_id=rv.reservation_id) AS appr "
                    + "FROM reservations rv JOIN users u ON u.user_id=rv.user_id "
                    + "LEFT JOIN check_ins ci ON ci.reservation_id=rv.reservation_id "
                    + "LEFT JOIN reservation_ext e ON e.reservation_id=rv.reservation_id ORDER BY rv.start_time DESC";
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    ResourceItem res = resources.get(String.valueOf(rs.getInt("resource_id")));
                    if (res == null) {
                        continue;
                    }
                    LocalDateTime start = LocalDateTime.parse(rs.getString("start_time"));
                    LocalDateTime end = LocalDateTime.parse(rs.getString("end_time"));
                    String att = rs.getString("attendance_status");
                    boolean noShow = "NO_SHOW".equals(att);
                    LocalTime checkIn = null;
                    if (rs.getString("check_in_time") != null) {
                        checkIn = parseDateTime(rs.getString("check_in_time")).toLocalTime().withSecond(0).withNano(0);
                    }
                    list.add(new ReservationItem(String.valueOf(rs.getInt("reservation_id")), String.valueOf(rs.getInt("user_id")),
                            rs.getString("uname"), res.id(), res.name(), res.type(), start.toLocalDate(), start.toLocalTime(),
                            end.toLocalTime(), rs.getString("purpose"), rs.getString("attendees") == null ? 1 : rs.getInt("attendees"),
                            nz(rs.getString("notes")), statusOf(rs.getString("status"), noShow, rs.getInt("appr") > 0), checkIn,
                            noShow, nz(rs.getString("approver_note"))));
                }
            }
            return list;
        });
    }

    static ReservationStatus statusOf(String db, boolean noShow, boolean hadApproval) {
        if (noShow) {
            return ReservationStatus.EXPIRED;
        }
        return switch (db) {
            case "PENDING" -> ReservationStatus.PENDING;
            case "REJECTED" -> ReservationStatus.REJECTED;
            case "CANCELLED" -> ReservationStatus.CANCELLED;
            case "COMPLETED" -> ReservationStatus.COMPLETED;
            case "CHECKED_IN" -> ReservationStatus.CONFIRMED;
            default -> hadApproval ? ReservationStatus.APPROVED : ReservationStatus.CONFIRMED;
        };
    }

    public Result<ReservationItem> createReservation(UserItem user, ResourceItem resource, LocalDate date, LocalTime start,
                                                     LocalTime end, String purpose, int attendees, String notes) {
        return attempt(c -> {
            String problem = validate(c, user, resource, date, start, end, attendees, null);
            if (problem != null) {
                return Result.<ReservationItem>fail(problem);
            }
            ApprovalPlan plan = planFor(c, user, resource, start, end);
            boolean approval = plan.needsApproval();
            int id;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO reservations (user_id,start_time,end_time,purpose,status) VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, Integer.parseInt(user.id()));
                ps.setString(2, date.atTime(start).toString());
                ps.setString(3, date.atTime(end).toString());
                ps.setString(4, purpose);
                ps.setString(5, approval ? "PENDING" : "APPROVED");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            exec(c, "INSERT INTO reservation_resources (reservation_id,resource_id) VALUES (?,?)", id, Integer.parseInt(resource.id()));
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO reservation_ext (reservation_id,attendees,notes) VALUES (?,?,?)")) {
                ps.setInt(1, id);
                ps.setInt(2, attendees);
                ps.setString(3, notes);
                ps.executeUpdate();
            }
            if (approval) {
                int approvalId;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO approval_requests (reservation_id,created_at) VALUES (?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, id);
                    ps.setString(2, LocalDateTime.now().withNano(0).toString());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        approvalId = rs.getInt(1);
                    }
                }
                int steps = plan.getSteps().size();
                for (int s = 1; s <= steps; s++) {
                    exec(c, "INSERT INTO approval_steps (approval_id,step_order) VALUES (?,?)", approvalId, s);
                }
                history(c, approvalId, "Request submitted by " + user.name());
                for (int managerId : managerIds(c)) {
                    notify(c, managerId, "New approval request", user.name() + " requested " + resource.name() + " on "
                            + date + ".", NotificationCategory.APPROVAL);
                }
            }
            String when = com.campushub.presentation.util.Formats.SHORT_DATE.format(date) + " ("
                    + com.campushub.presentation.util.Formats.range(start, end) + ")";
            notify(c, Integer.parseInt(user.id()), approval ? "Reservation submitted" : "Reservation confirmed",
                    resource.name() + " on " + when + (approval ? " is waiting for approval." : " is confirmed."), NotificationCategory.RESERVATION);
            activity(c, user.name() + " reserved " + resource.name(), "calendar", BadgeKind.PRIMARY);
            return Result.ok(new ReservationItem(String.valueOf(id), user.id(), user.name(), resource.id(), resource.name(), resource.type(),
                    date, start, end, purpose, attendees, notes, approval ? ReservationStatus.PENDING : ReservationStatus.CONFIRMED,
                    null, false, ""));
        });
    }

    /** Rules shared by create and modify. Returns a message, or null when the booking is allowed. */
    private String validate(Connection c, UserItem user, ResourceItem resource, LocalDate date, LocalTime start, LocalTime end,
                            int attendees, Integer ignoreReservation) throws SQLException {
        if (user.status() != UserStatus.ACTIVE) {
            return "Your account is suspended and cannot make reservations.";
        }
        if (!end.isAfter(start)) {
            return "The end time must be after the start time.";
        }
        if (date.atTime(start).isBefore(LocalDateTime.now())) {
            return "The start time is in the past.";
        }
        if (isUnderMaintenance(resource, date)) {
            return resource.name() + " is under maintenance on that date.";
        }
        if (start.isBefore(resource.opensAt()) || end.isAfter(resource.closesAt())) {
            return resource.name() + " is only open " + resource.hoursLabel() + ".";
        }
        if (attendees > resource.capacity()) {
            return "Capacity exceeded: " + resource.name() + " holds " + resource.capacityLabel() + ".";
        }
        ApprovalPlan plan = planFor(c, user, resource, start, end);
        if (plan.isRejected()) {
            return plan.getRejection() + ".";
        }
        int maxActive = user.role().maxActive();
        if (maxActive > 0) {
            int active = Integer.parseInt(scalar(c, "SELECT count(*) FROM reservations WHERE user_id=? AND status IN ('PENDING','APPROVED','CHECKED_IN') "
                    + "AND end_time>? AND reservation_id<>?", Integer.parseInt(user.id()), LocalDateTime.now().toString(),
                    ignoreReservation == null ? -1 : ignoreReservation));
            if (active >= maxActive) {
                return "You already have " + active + " active reservations (limit " + maxActive + ").";
            }
        }
        if (hasConflict(c, resource, date.atTime(start), date.atTime(end), ignoreReservation)) {
            return resource.name() + " is already booked at that time"
                    + (resource.type() == ResourceType.LABORATORY ? " (labs need a " + LAB_BUFFER_MINUTES + "-minute buffer)" : "") + ". "
                    + "You can join the waitlist.";
        }
        return null;
    }

    /** Eligibility and approval steps from the Chain of Responsibility in {@code com.campushub.approval}. */
    private ApprovalPlan planFor(Connection c, UserItem user, ResourceItem resource, LocalTime start, LocalTime end) throws SQLException {
        double hours = java.time.Duration.between(start, end).toMinutes() / 60.0;
        boolean trainingValid = !resource.requiresSafetyTraining() || trainings(c, Integer.parseInt(user.id())).stream()
                .anyMatch(t -> t.valid() && t.name().equalsIgnoreCase(SAFETY_TRAINING));
        return planner.plan(new ApprovalContext(hours, user.role().maxHours(), resource.requiresSafetyTraining(), trainingValid,
                resource.requiresSafetyTraining() && resource.requiresApproval(), resource.requiresApproval()));
    }

    public Result<ReservationItem> updateReservation(ReservationItem r, UserItem actor, ResourceItem resource) {
        return attempt(c -> {
            String problem = validate(c, actor, resource, r.date(), r.start(), r.end(), r.attendees(), Integer.parseInt(r.id()));
            if (problem != null) {
                return Result.<ReservationItem>fail(problem);
            }
            int id = Integer.parseInt(r.id());
            try (PreparedStatement ps = c.prepareStatement("UPDATE reservations SET start_time=?, end_time=?, purpose=? WHERE reservation_id=?")) {
                ps.setString(1, r.date().atTime(r.start()).toString());
                ps.setString(2, r.date().atTime(r.end()).toString());
                ps.setString(3, r.purpose());
                ps.setInt(4, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO reservation_ext (reservation_id,attendees,notes,approver_note) "
                    + "VALUES (?,?,?,(SELECT approver_note FROM reservation_ext WHERE reservation_id=?))")) {
                ps.setInt(1, id);
                ps.setInt(2, r.attendees());
                ps.setString(3, r.notes());
                ps.setInt(4, id);
                ps.executeUpdate();
            }
            activity(c, r.requesterName() + " changed the reservation for " + r.resourceName(), "edit", BadgeKind.INFO);
            return Result.ok(r);
        });
    }

    public Result<Boolean> cancelReservation(String id, String actorName) {
        return attempt(c -> {
            int rid = Integer.parseInt(id);
            String status = scalar(c, "SELECT status FROM reservations WHERE reservation_id=?", rid);
            if (!List.of("PENDING", "APPROVED", "CHECKED_IN").contains(status)) {
                return Result.<Boolean>fail("This reservation can no longer be cancelled.");
            }
            exec(c, "UPDATE reservations SET status='CANCELLED' WHERE reservation_id=?", rid);
            exec(c, "UPDATE approval_requests SET status='REJECTED' WHERE reservation_id=? AND status='PENDING'", rid);
            ReservationInfo info = info(c, rid);
            notify(c, info.userId, "Reservation cancelled", info.resourceName + " on " + info.start.toLocalDate() + " was cancelled.",
                    NotificationCategory.RESERVATION);
            activity(c, actorName + " cancelled " + info.resourceName, "x-circle", BadgeKind.DANGER);
            promoteWaitlist(c, info);
            return Result.ok(true);
        });
    }

    public Result<Boolean> checkIn(String id) {
        return checkIn(id, LocalDateTime.now());
    }

    /** Check-in is allowed from 10 minutes before the start until 15 minutes after it. */
    public Result<Boolean> checkIn(String id, LocalDateTime now) {
        return attempt(c -> {
            int rid = Integer.parseInt(id);
            String status = scalar(c, "SELECT status FROM reservations WHERE reservation_id=?", rid);
            if (!"APPROVED".equals(status)) {
                return Result.<Boolean>fail("Only approved reservations can be checked in.");
            }
            LocalDateTime startsAt = info(c, rid).start;
            if (now.isBefore(startsAt.minusMinutes(CHECK_IN_EARLY_MINUTES))) {
                return Result.<Boolean>fail("Check-in opens " + CHECK_IN_EARLY_MINUTES + " minutes before the start time ("
                        + startsAt.toLocalTime() + ").");
            }
            if (now.isAfter(startsAt.plusMinutes(CHECK_IN_GRACE_MINUTES))) {
                return Result.<Boolean>fail("The check-in window closed " + CHECK_IN_GRACE_MINUTES
                        + " minutes after the start time. This reservation can be recorded as a no-show.");
            }
            exec(c, "INSERT OR IGNORE INTO check_ins (reservation_id) VALUES (?)", rid);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE check_ins SET checked_in=1, check_in_time=?, attendance_status='CHECKED_IN' WHERE reservation_id=?")) {
                ps.setString(1, LocalDateTime.now().withNano(0).toString());
                ps.setInt(2, rid);
                ps.executeUpdate();
            }
            exec(c, "UPDATE reservations SET status='CHECKED_IN' WHERE reservation_id=?", rid);
            ReservationInfo info = info(c, rid);
            activity(c, info.userName + " checked in to " + info.resourceName, "log-in", BadgeKind.SUCCESS);
            return Result.ok(true);
        });
    }

    public Result<Boolean> markNoShow(String id) {
        return markNoShow(id, LocalDateTime.now());
    }

    /** A no-show can be recorded once the 15-minute grace period after the start has passed. */
    public Result<Boolean> markNoShow(String id, LocalDateTime now) {
        return attempt(c -> {
            int rid = Integer.parseInt(id);
            String status = scalar(c, "SELECT status FROM reservations WHERE reservation_id=?", rid);
            if (!"APPROVED".equals(status)) {
                return Result.<Boolean>fail("Only approved reservations that were not checked in can be marked as no-show.");
            }
            if (now.isBefore(info(c, rid).start.plusMinutes(CHECK_IN_GRACE_MINUTES))) {
                return Result.<Boolean>fail("A no-show can only be recorded " + CHECK_IN_GRACE_MINUTES + " minutes after the start time.");
            }
            exec(c, "INSERT OR IGNORE INTO check_ins (reservation_id) VALUES (?)", rid);
            exec(c, "UPDATE check_ins SET checked_in=0, attendance_status='NO_SHOW' WHERE reservation_id=?", rid);
            exec(c, "UPDATE reservations SET status='CANCELLED' WHERE reservation_id=?", rid);
            ReservationInfo info = info(c, rid);
            notify(c, info.userId, "No-show recorded", "You did not check in to " + info.resourceName + ". The slot was released.",
                    NotificationCategory.CHECK_IN);
            activity(c, "No-show recorded for " + info.userName, "alert", BadgeKind.WARNING);
            promoteWaitlist(c, info);
            return Result.ok(true);
        });
    }

    /** Reservations that ended: checked-in ones become COMPLETED, unanswered requests are cancelled. */
    public void sweepFinished() {
        tx(c -> {
            String now = LocalDateTime.now().withNano(0).toString();
            exec(c, "UPDATE reservations SET status='COMPLETED' WHERE status IN ('CHECKED_IN') AND end_time<?", now);
            exec(c, "UPDATE reservations SET status='CANCELLED' WHERE status='PENDING' AND end_time<?", now);
            return null;
        });
    }

    private record ReservationInfo(int userId, String userName, String resourceName, int resourceId, LocalDateTime start, LocalDateTime end) {
    }

    private ReservationInfo info(Connection c, int rid) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT rv.user_id, u.name, r.name, r.resource_id, rv.start_time, rv.end_time FROM reservations rv JOIN users u ON u.user_id=rv.user_id "
                        + "JOIN reservation_resources rr ON rr.reservation_id=rv.reservation_id JOIN resources r ON r.resource_id=rr.resource_id "
                        + "WHERE rv.reservation_id=?")) {
            ps.setInt(1, rid);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new ReservationInfo(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4),
                        LocalDateTime.parse(rs.getString(5)), LocalDateTime.parse(rs.getString(6)));
            }
        }
    }

    // ------------------------------------------------------------------ approvals

    public List<ApprovalItem> loadApprovals(Map<String, ResourceItem> resources, Map<String, UserItem> users, Map<String, ReservationItem> reservations) {
        return tx(c -> {
            List<ApprovalItem> list = new ArrayList<>();
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(
                    "SELECT approval_id, reservation_id, status, created_at FROM approval_requests ORDER BY approval_id DESC")) {
                while (rs.next()) {
                    int approvalId = rs.getInt(1);
                    ReservationItem res = reservations.get(String.valueOf(rs.getInt(2)));
                    if (res == null) {
                        continue;
                    }
                    ResourceItem resource = resources.get(res.resourceId());
                    UserItem user = users.get(res.userId());
                    List<String> stepStatus = new ArrayList<>();
                    try (PreparedStatement ps = c.prepareStatement("SELECT status FROM approval_steps WHERE approval_id=? ORDER BY step_order")) {
                        ps.setInt(1, approvalId);
                        try (ResultSet s = ps.executeQuery()) {
                            while (s.next()) {
                                stepStatus.add(s.getString(1));
                            }
                        }
                    }
                    int total = Math.max(1, stepStatus.size());
                    int stage = stepStatus.indexOf("PENDING") + 1;
                    if (stage == 0) {
                        stage = total;
                    }
                    ResourceItem stageResource = resources.get(res.resourceId());
                    boolean safetyOnly = stageResource != null && stageResource.requiresSafetyTraining() && !stageResource.requiresApproval();
                    String stageName = total == 2 ? (stage == 1 ? "Safety review" : "Facility manager") : safetyOnly ? "Safety review" : "Facility manager";
                    List<String> history = new ArrayList<>();
                    try (PreparedStatement ps = c.prepareStatement("SELECT line, created_at FROM approval_history WHERE approval_id=? ORDER BY history_id")) {
                        ps.setInt(1, approvalId);
                        try (ResultSet h = ps.executeQuery()) {
                            while (h.next()) {
                                history.add(h.getString(1) + " · " + com.campushub.presentation.util.Formats.dateTime(parseDateTime(h.getString(2))));
                            }
                        }
                    }
                    boolean safety = resource != null && resource.requiresSafetyTraining();
                    list.add(new ApprovalItem(String.valueOf(approvalId), res.id(), res.requesterName(),
                            user == null ? "" : user.universityId(), user == null ? Role.STUDENT : user.role(),
                            user == null ? "" : user.email(), res.resourceName(), res.resourceType(),
                            resource == null ? "" : resource.building(), res.date(), res.start(), res.end(), res.purpose(),
                            res.attendees(), safety, !safety || (user != null && user.hasValidTraining(SAFETY_TRAINING)), stage, total,
                            stageName, ApprovalState.valueOf(rs.getString(3)), parseDateTime(rs.getString(4)), List.copyOf(history)));
                }
            }
            return list;
        });
    }

    public Result<Boolean> decide(String approvalId, ApprovalState state, String actor, String note) {
        return attempt(c -> {
            int aid = Integer.parseInt(approvalId);
            if (!"PENDING".equals(scalar(c, "SELECT status FROM approval_requests WHERE approval_id=?", aid))) {
                return Result.<Boolean>fail("This request has already been decided.");
            }
            int reservationId = Integer.parseInt(scalar(c, "SELECT reservation_id FROM approval_requests WHERE approval_id=?", aid));
            boolean approved = state == ApprovalState.APPROVED;
            String stepId = scalar(c, "SELECT step_id FROM approval_steps WHERE approval_id=? AND status='PENDING' ORDER BY step_order LIMIT 1", aid);
            if (stepId != null) {
                try (PreparedStatement ps = c.prepareStatement("UPDATE approval_steps SET status=?, decision_time=? WHERE step_id=?")) {
                    ps.setString(1, approved ? "APPROVED" : "REJECTED");
                    ps.setString(2, LocalDateTime.now().withNano(0).toString());
                    ps.setInt(3, Integer.parseInt(stepId));
                    ps.executeUpdate();
                }
            }
            boolean finished = !approved || scalar(c, "SELECT step_id FROM approval_steps WHERE approval_id=? AND status='PENDING' LIMIT 1", aid) == null;
            history(c, aid, (approved ? "Approved" : "Rejected") + " by " + actor + (note == null || note.isBlank() ? "" : " – " + note));
            ReservationInfo info = info(c, reservationId);
            if (finished) {
                exec(c, "UPDATE approval_requests SET status=? WHERE approval_id=?", approved ? "APPROVED" : "REJECTED", aid);
                exec(c, "UPDATE reservations SET status=? WHERE reservation_id=?", approved ? "APPROVED" : "REJECTED", reservationId);
                try (PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO reservation_ext (reservation_id,attendees,notes,approver_note) "
                        + "VALUES (?, COALESCE((SELECT attendees FROM reservation_ext WHERE reservation_id=?),1), (SELECT notes FROM reservation_ext WHERE reservation_id=?), ?)")) {
                    ps.setInt(1, reservationId);
                    ps.setInt(2, reservationId);
                    ps.setInt(3, reservationId);
                    ps.setString(4, note);
                    ps.executeUpdate();
                }
                notify(c, info.userId, approved ? "Reservation approved" : "Reservation rejected",
                        info.resourceName + (approved ? " was approved." : " was rejected." + (note == null || note.isBlank() ? "" : " Reason: " + note)),
                        NotificationCategory.APPROVAL);
                if (!approved) {
                    promoteWaitlist(c, info);
                }
            }
            activity(c, info.resourceName + " request " + (approved ? "approved" : "rejected") + " by " + actor,
                    approved ? "check-circle" : "x-circle", approved ? BadgeKind.SUCCESS : BadgeKind.DANGER);
            return Result.ok(true);
        });
    }

    // ------------------------------------------------------------------ waitlist

    public List<WaitlistItem> loadWaitlist(String userId, Map<String, ResourceItem> resources) {
        return tx(c -> {
            List<WaitlistItem> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT waitlist_id, resource_id, start_time, end_time, status, joined_at FROM waitlists WHERE user_id=? AND status IN ('WAITING','NOTIFIED') ORDER BY start_time")) {
                ps.setInt(1, Integer.parseInt(userId));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ResourceItem res = resources.get(String.valueOf(rs.getInt(2)));
                        if (res == null) {
                            continue;
                        }
                        LocalDateTime s = LocalDateTime.parse(rs.getString(3));
                        LocalDateTime e = LocalDateTime.parse(rs.getString(4));
                        int position = 1 + Integer.parseInt(scalar(c, "SELECT count(*) FROM waitlists WHERE resource_id=? AND status IN ('WAITING','NOTIFIED') "
                                + "AND start_time<? AND end_time>? AND waitlist_id<?", rs.getInt(2), e.toString(), s.toString(), rs.getInt(1)));
                        int queue = Integer.parseInt(scalar(c, "SELECT count(*) FROM waitlists WHERE resource_id=? AND status IN ('WAITING','NOTIFIED') "
                                + "AND start_time<? AND end_time>?", rs.getInt(2), e.toString(), s.toString()));
                        list.add(new WaitlistItem(String.valueOf(rs.getInt(1)), res.id(), res.name(), res.type(), s.toLocalDate(),
                                s.toLocalTime(), e.toLocalTime(), true, position, queue, "NOTIFIED".equals(rs.getString(5))));
                    }
                }
            }
            return list;
        });
    }

    public Result<Boolean> joinWaitlist(String userId, ResourceItem resource, LocalDate date, LocalTime start, LocalTime end) {
        return attempt(c -> {
            if (!end.isAfter(start)) {
                return Result.<Boolean>fail("The end time must be after the start time.");
            }
            String existing = scalar(c, "SELECT waitlist_id FROM waitlists WHERE user_id=? AND resource_id=? AND start_time=? AND end_time=? "
                    + "AND status IN ('WAITING','NOTIFIED')", Integer.parseInt(userId), Integer.parseInt(resource.id()),
                    date.atTime(start).toString(), date.atTime(end).toString());
            if (existing != null) {
                return Result.<Boolean>fail("You are already on the waitlist for this slot.");
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO waitlists (user_id,resource_id,start_time,end_time,joined_at) VALUES (?,?,?,?,?)")) {
                ps.setInt(1, Integer.parseInt(userId));
                ps.setInt(2, Integer.parseInt(resource.id()));
                ps.setString(3, date.atTime(start).toString());
                ps.setString(4, date.atTime(end).toString());
                ps.setString(5, LocalDateTime.now().withNano(0).toString());
                ps.executeUpdate();
            }
            notify(c, Integer.parseInt(userId), "Joined waitlist", resource.name() + " · " + date + " " + start + "–" + end, NotificationCategory.WAITLIST);
            return Result.ok(true);
        });
    }

    public Result<Boolean> leaveWaitlist(String waitlistId) {
        return attempt(c -> {
            exec(c, "UPDATE waitlists SET status='CANCELLED' WHERE waitlist_id=?", Integer.parseInt(waitlistId));
            return Result.ok(true);
        });
    }

    /** First person in the queue for an overlapping slot is told that it is free again. */
    private void promoteWaitlist(Connection c, ReservationInfo freed) throws SQLException {
        boolean needsTraining = "1".equals(scalar(c, "SELECT requires_safety FROM resource_ext WHERE resource_id=?", freed.resourceId));
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT waitlist_id, user_id FROM waitlists WHERE resource_id=? AND status='WAITING' AND start_time<? AND end_time>? "
                        + "ORDER BY waitlist_id")) {
            ps.setInt(1, freed.resourceId);
            ps.setString(2, freed.end.toString());
            ps.setString(3, freed.start.toString());
            List<int[]> queue = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    queue.add(new int[] {rs.getInt(1), rs.getInt(2)});
                }
            }
            for (int[] entry : queue) {
                boolean eligible = !needsTraining || trainings(c, entry[1]).stream()
                        .anyMatch(t -> t.valid() && t.name().equalsIgnoreCase(SAFETY_TRAINING));
                if (!eligible) {
                    continue;
                }
                exec(c, "UPDATE waitlists SET status='NOTIFIED' WHERE waitlist_id=?", entry[0]);
                notify(c, entry[1], "A waitlisted slot is available", freed.resourceName + " on " + freed.start.toLocalDate()
                        + " is free again. Reserve it before someone else does.", NotificationCategory.WAITLIST);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ notifications / activity

    public List<NotificationItem> loadNotifications(String userId) {
        return tx(c -> {
            List<NotificationItem> list = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT notification_id,title,message,category,created_at,is_read FROM notifications WHERE user_id=? ORDER BY notification_id DESC")) {
                ps.setInt(1, Integer.parseInt(userId));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new NotificationItem(String.valueOf(rs.getInt(1)), rs.getString(2), rs.getString(3),
                                NotificationCategory.valueOf(rs.getString(4)), parseDateTime(rs.getString(5)), rs.getInt(6) == 1));
                    }
                }
            }
            return list;
        });
    }

    public void setNotificationRead(String id, boolean read) {
        tx(c -> {
            exec(c, "UPDATE notifications SET is_read=? WHERE notification_id=?", read ? 1 : 0, Integer.parseInt(id));
            return null;
        });
    }

    public void markAllRead(String userId) {
        tx(c -> {
            exec(c, "UPDATE notifications SET is_read=1 WHERE user_id=?", Integer.parseInt(userId));
            return null;
        });
    }

    public void clearNotifications(String userId) {
        tx(c -> {
            exec(c, "DELETE FROM notifications WHERE user_id=?", Integer.parseInt(userId));
            return null;
        });
    }

    public List<ActivityItem> loadActivity() {
        return tx(c -> {
            List<ActivityItem> list = new ArrayList<>();
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(
                    "SELECT text, created_at, icon, tone FROM activity_log ORDER BY activity_id DESC LIMIT 12")) {
                while (rs.next()) {
                    list.add(new ActivityItem(rs.getString(1), parseDateTime(rs.getString(2)), rs.getString(3), BadgeKind.valueOf(rs.getString(4))));
                }
            }
            return list;
        });
    }

    // ------------------------------------------------------------------ helpers

    private List<Integer> managerIds(Connection c) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT u.user_id FROM users u LEFT JOIN user_ext e ON e.user_id=u.user_id WHERE u.user_type IN ('STAFF','ADMIN') AND u.account_status='ACTIVE'")) {
            while (rs.next()) {
                ids.add(rs.getInt(1));
            }
        }
        return ids;
    }

    void notify(Connection c, int userId, String title, String message, NotificationCategory category) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO notifications (user_id,title,message,category,created_at) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, userId);
            ps.setString(2, title);
            ps.setString(3, message);
            ps.setString(4, category.name());
            ps.setString(5, LocalDateTime.now().withNano(0).toString());
            ps.executeUpdate();
        }
    }

    void activity(Connection c, String text, String icon, BadgeKind tone) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO activity_log (text,icon,tone,created_at) VALUES (?,?,?,?)")) {
            ps.setString(1, text);
            ps.setString(2, icon);
            ps.setString(3, tone.name());
            ps.setString(4, LocalDateTime.now().withNano(0).toString());
            ps.executeUpdate();
        }
    }

    private void history(Connection c, int approvalId, String line) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO approval_history (approval_id,line,created_at) VALUES (?,?,?)")) {
            ps.setInt(1, approvalId);
            ps.setString(2, line);
            ps.setString(3, LocalDateTime.now().withNano(0).toString());
            ps.executeUpdate();
        }
    }

    private static void exec(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            ps.executeUpdate();
        }
    }

    private static String scalar(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    static LocalDateTime parseDateTime(String s) {
        return LocalDateTime.parse(s.trim().replace(' ', 'T'));
    }

    private static LocalTime parseTime(String s) {
        return LocalTime.parse(s.length() > 5 ? s.substring(0, 5) : s);
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String firstNonNull(String... values) {
        for (String v : values) {
            if (v != null) {
                return v;
            }
        }
        return "";
    }
}
