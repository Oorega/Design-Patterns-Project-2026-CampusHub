package com.campushub.presentation.data;

import com.campushub.presentation.viewmodel.*;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.IntegerBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The GUI's view of the database. Holds observable lists (so screens and the unread badge update) that are reloaded
 * from SQLite after every change, and forwards all rules and writes to {@link CampusRepository}.
 * Every mutating method returns a {@link Result}; screens show {@code error()} when something is refused.
 */
public final class CampusData {

    private final CampusRepository repo = new CampusRepository();

    private final ObservableList<ResourceItem> resources = FXCollections.observableArrayList();
    private final ObservableList<ReservationItem> reservations = FXCollections.observableArrayList();
    private final ObservableList<ApprovalItem> approvals = FXCollections.observableArrayList();
    private final ObservableList<WaitlistItem> waitlist = FXCollections.observableArrayList();
    private final ObservableList<NotificationItem> notifications = FXCollections.observableArrayList();
    private final ObservableList<UserItem> users = FXCollections.observableArrayList();
    private final ObservableList<ActivityItem> activity = FXCollections.observableArrayList();
    private final IntegerBinding unreadCount =
            Bindings.createIntegerBinding(() -> (int) notifications.stream().filter(n -> !n.read()).count(), notifications);

    private UserItem currentUser;

    // ------------------------------------------------------------------ session

    /** Checks the credentials against the users table. On success the user becomes the current user. */
    public Result<UserItem> login(String idOrEmail, String password) {
        try {
            Optional<UserItem> user = repo.authenticate(idOrEmail, password);
            if (user.isEmpty()) {
                return Result.fail("Incorrect email/ID or password.");
            }
            if (user.get().status() != UserStatus.ACTIVE) {
                return Result.fail("This account is suspended. Please contact an administrator.");
            }
            currentUser = user.get();
            repo.sweepFinished();
            reload();
            return Result.ok(currentUser);
        } catch (CampusRepository.DataException e) {
            return Result.fail("The database could not be read: " + e.getMessage());
        }
    }

    public void logout() {
        currentUser = null;
        resources.clear();
        reservations.clear();
        approvals.clear();
        waitlist.clear();
        notifications.clear();
        users.clear();
        activity.clear();
    }

    public UserItem currentUser() {
        return currentUser;
    }

    /** Reloads every list from the database. */
    public void reload() {
        if (currentUser == null) {
            return;
        }
        List<ResourceItem> res = repo.loadResources();
        Map<String, ResourceItem> resMap = res.stream().collect(Collectors.toMap(ResourceItem::id, Function.identity()));
        List<UserItem> allUsers = repo.loadUsers();
        Map<String, UserItem> userMap = allUsers.stream().collect(Collectors.toMap(UserItem::id, Function.identity()));
        List<ReservationItem> reservationList = repo.loadReservations(resMap);
        Map<String, ReservationItem> reservationMap = reservationList.stream().collect(Collectors.toMap(ReservationItem::id, Function.identity()));
        UserItem refreshed = userMap.get(currentUser.id());
        if (refreshed != null) {
            currentUser = refreshed;
        }
        resources.setAll(res);
        users.setAll(allUsers);
        reservations.setAll(reservationList);
        approvals.setAll(repo.loadApprovals(resMap, userMap, reservationMap));
        waitlist.setAll(repo.loadWaitlist(currentUser.id(), resMap));
        notifications.setAll(repo.loadNotifications(currentUser.id()));
        activity.setAll(repo.loadActivity());
    }

    private <T> Result<T> refreshed(Result<T> result) {
        if (result.isOk()) {
            reload();
        }
        return result;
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
        return resources.stream().map(ResourceItem::building).filter(b -> !b.isBlank()).distinct().sorted().toList();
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

    /** Managers (staff/admin) see every reservation, everybody else only their own. */
    public List<ReservationItem> visibleReservations(UserItem user) {
        return reservations.stream().filter(r -> user.role().isManager() || r.userId().equals(user.id())).toList();
    }

    // ------------------------------------------------------------------ availability and reports (real data)

    public SlotAvailability slot(ResourceItem resource, LocalDate date, int hour) {
        return repo.slot(resource, date, hour);
    }

    public SlotAvailability window(ResourceItem resource, LocalDate date, LocalTime start, LocalTime end) {
        return repo.window(resource, date, start, end);
    }

    public ReportSummary report(String range) {
        return ReportSummary.compute(range, resources, reservations, LocalDate.now());
    }

    // ------------------------------------------------------------------ resources

    public Result<ResourceItem> saveResource(ResourceItem item) {
        return refreshed(repo.saveResource(item));
    }

    public Result<Boolean> deleteResource(String id) {
        return refreshed(repo.deleteResource(id));
    }

    // ------------------------------------------------------------------ reservations

    public Result<ReservationItem> createReservation(UserItem user, ResourceItem resource, LocalDate date, LocalTime start,
                                                     LocalTime end, String purpose, int attendees, String notes) {
        return refreshed(repo.createReservation(user, resource, date, start, end, purpose, attendees, notes));
    }

    public Result<ReservationItem> updateReservation(ReservationItem updated) {
        ResourceItem resource = findResource(updated.resourceId()).orElse(null);
        UserItem owner = findUser(updated.userId()).orElse(currentUser);
        if (resource == null) {
            return Result.fail("The resource no longer exists.");
        }
        return refreshed(repo.updateReservation(updated, owner, resource));
    }

    public Result<Boolean> cancelReservation(String id) {
        return refreshed(repo.cancelReservation(id, currentUser.name()));
    }

    public Result<Boolean> checkIn(String id) {
        return refreshed(repo.checkIn(id));
    }

    public Result<Boolean> markNoShow(String id) {
        return refreshed(repo.markNoShow(id));
    }

    // ------------------------------------------------------------------ approvals

    public Result<Boolean> decide(String approvalId, ApprovalState state, String actor, String note) {
        return refreshed(repo.decide(approvalId, state, actor, note));
    }

    // ------------------------------------------------------------------ waitlist

    public Result<Boolean> joinWaitlist(ResourceItem resource, LocalDate date, LocalTime start, LocalTime end) {
        return refreshed(repo.joinWaitlist(currentUser.id(), resource, date, start, end));
    }

    public Result<Boolean> leaveWaitlist(String id) {
        return refreshed(repo.leaveWaitlist(id));
    }

    // ------------------------------------------------------------------ notifications

    public void setNotificationRead(String id, boolean read) {
        repo.setNotificationRead(id, read);
        reload();
    }

    public void markAllNotificationsRead() {
        repo.markAllRead(currentUser.id());
        reload();
    }

    public void clearNotifications() {
        repo.clearNotifications(currentUser.id());
        reload();
    }

    // ------------------------------------------------------------------ users

    public Result<UserItem> addUser(String name, String email, String universityId, Role role) {
        return refreshed(repo.addUser(name, email, universityId, role));
    }

    public Result<UserItem> updateUser(UserItem updated) {
        return refreshed(repo.updateUser(updated));
    }

    public Result<Boolean> changePassword(String oldPassword, String newPassword) {
        return repo.changePassword(currentUser.id(), oldPassword, newPassword);
    }
}
