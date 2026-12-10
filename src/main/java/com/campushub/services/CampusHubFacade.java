package com.campushub.services;

import com.campushub.calendar.CalendarAdapter;
import com.campushub.calendar.CalendarExporter;
import com.campushub.calendar.ExternalCalendarService;
import com.campushub.approval.ApprovalContext;
import com.campushub.approval.ApprovalPlan;
import com.campushub.approval.ApprovalPlanner;
import com.campushub.booking.EquipmentLoanBuilder;
import com.campushub.booking.LabSessionBuilder;
import com.campushub.booking.ReservationBuilder;
import com.campushub.booking.ReservationDirector;
import com.campushub.booking.ReservationRequest;
import com.campushub.booking.StudySessionBuilder;
import com.campushub.database.DatabaseConnection;
import com.campushub.database.dao.ApprovalRequestDAO;
import com.campushub.database.dao.ApprovalStepDAO;
import com.campushub.database.dao.PrerequisiteDAO;
import com.campushub.database.dao.ReservationDAO;
import com.campushub.database.dao.ReservationResourceDAO;
import com.campushub.database.dao.ResourceDAO;
import com.campushub.database.dao.UserPrerequisiteDAO;
import com.campushub.database.dao.WaitlistDAO;
import com.campushub.database.model.Prerequisite;
import com.campushub.database.model.Reservation;
import com.campushub.database.model.Resource;
import com.campushub.database.model.User;
import com.campushub.resource.BookableResource;
import com.campushub.resource.EquipmentCreator;
import com.campushub.resource.LaboratoryCreator;
import com.campushub.resource.ResourceCreator;
import com.campushub.resource.StudyRoomCreator;
import com.campushub.access.ReservationProxy;
import com.campushub.waitlist.CheckInService;
import com.campushub.waitlist.EventType;
import com.campushub.waitlist.ReservationEvent;
import com.campushub.waitlist.ReservationEventPublisher;
import com.campushub.waitlist.WaitlistModule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class CampusHubFacade {

    private static final String SAFETY_TRAINING = "Laboratory Safety";

    private final ReservationService reservationService = new ReservationService();
    private final ReservationProxy bookingProxy = new ReservationProxy(reservationService);
    private final ReservationDirector director = new ReservationDirector();
    private final ApprovalPlanner approvalPlanner = new ApprovalPlanner();
    private final CheckInService checkInService = new CheckInService(reservationService);
    private final CalendarExporter calendarExporter = new CalendarAdapter(new ExternalCalendarService());
    private final ReservationEventPublisher publisher = ReservationEventPublisher.getInstance();

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final ReservationResourceDAO reservationResourceDAO = new ReservationResourceDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final PrerequisiteDAO prerequisiteDAO = new PrerequisiteDAO();
    private final UserPrerequisiteDAO userPrereqDAO = new UserPrerequisiteDAO();
    private final WaitlistDAO waitlistDAO = new WaitlistDAO();
    private final ApprovalRequestDAO approvalRequestDAO = new ApprovalRequestDAO();
    private final ApprovalStepDAO approvalStepDAO = new ApprovalStepDAO();

    public CampusHubFacade() {
        WaitlistModule.init();
    }

    /**
     * Books any resource. The Factory Method creator and the Builder are chosen from the resource's own category
     * (resource_ext), so the caller cannot skip a laboratory's review by asking for the wrong kind of booking.
     * Pass {@code null} for {@code end} or {@code purpose} to use the builder's default duration / purpose.
     */
    public String book(User user, int resourceId, LocalDateTime start, LocalDateTime end, String purpose) {
        try {
            String category = categoryOf(resourceId);
            switch (category) {
                case "LABORATORY":
                    return reserve(user, resourceId, start, end, purpose, new LaboratoryCreator(), new LabSessionBuilder());
                case "EQUIPMENT":
                    return reserve(user, resourceId, start, end, purpose, new EquipmentCreator(), new EquipmentLoanBuilder());
                default:
                    return reserve(user, resourceId, start, end, purpose, new StudyRoomCreator(), new StudySessionBuilder());
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public String bookStudyRoom(User user, int resourceId, LocalDateTime start) {
        return book(user, resourceId, start, null, null);
    }

    public String bookLab(User user, int resourceId, LocalDateTime start) {
        return book(user, resourceId, start, null, null);
    }

    public String borrowEquipment(User user, int resourceId, LocalDateTime start) {
        return book(user, resourceId, start, null, null);
    }

    public String cancelReservation(int reservationId) {
        try {
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            if (reservation == null) return "Reservation not found.";
            int resourceId = resourceOf(reservationId);

            reservationService.cancelReservation(reservation);

            publisher.publish(new ReservationEvent(EventType.RESERVATION_CANCELLED, reservationId,
                    resourceId, reservation.getUserId(), "Your reservation was cancelled."));
            publisher.publish(new ReservationEvent(EventType.SLOT_RELEASED, reservationId,
                    resourceId, reservation.getUserId(), "Slot released."));
            return "Reservation #" + reservationId + " cancelled.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public String checkIn(int reservationId) {
        try {
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            if (reservation == null) return "Reservation not found.";
            boolean done = checkInService.checkIn(reservation);
            return done ? "Checked in." : "Check-in refused (not approved, or outside the check-in window).";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public String joinWaitlist(User user, int resourceId, LocalDateTime start, LocalDateTime end) {
        try {
            int id = waitlistDAO.joinWaitlist(user.getUserId(), resourceId, start, end);
            return id == -1 ? "Could not join the waitlist." : "Added to the waitlist (entry #" + id + ").";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public String exportToCalendar(int reservationId) {
        try {
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            if (reservation == null) return "Reservation not found.";
            Resource resource = resourceDAO.getResourceById(resourceOf(reservationId));
            calendarExporter.exportReservation(reservation, resource.getName());
            return "Exported to calendar.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    private String reserve(User user, int resourceId, LocalDateTime start, LocalDateTime end, String purpose,
                           ResourceCreator creator, ReservationBuilder builder) {
        try {
            Resource row = resourceDAO.getResourceById(resourceId);
            if (row == null) return "Resource not found.";

            // Factory Method
            BookableResource resource = creator.openForBooking(row.getName());

            // Builder
            director.setBuilder(builder);
            director.constructRequest(user.getUserId(), resourceId, start);
            ReservationRequest request = director.getRequest();
            if (end != null) request.setEndTime(end);
            if (purpose != null && !purpose.isBlank()) request.setPurpose(purpose);

            // The resource's real flags decide the reviews, not the kind of builder that was used.
            boolean needsApproval = flag(resourceId, "requires_approval");
            boolean needsSafety = flag(resourceId, "requires_safety");
            request.setAdminApprovalNeeded(needsApproval);
            request.setSafetyReviewNeeded(needsSafety && needsApproval);

            // Chain of Responsibility
            ApprovalPlan plan = approvalPlanner.plan(contextFor(user, request));
            if (plan.isRejected()) {
                return "Rejected: " + plan.getRejection();
            }

            // Strategy
            reservationService.setConflictStrategy(resource.getConflictStrategy());

            // Proxy
            boolean booked = bookingProxy.book(user, resourceId,
                    request.getStartTime(), request.getEndTime(), request.getPurpose());
            if (!booked) {
                return "Not booked: " + bookingProxy.getLastMessage();
            }

            // State + Observer
            Reservation saved = findSaved(user.getUserId(), resourceId, request.getStartTime());
            if (plan.needsApproval()) {
                createApprovalRequest(saved.getReservationId(), plan);
                return "Reservation #" + saved.getReservationId() + " is PENDING. Waiting for: " + plan.getSteps();
            }
            reservationService.approveReservation(saved);
            publisher.publish(new ReservationEvent(EventType.APPROVED, saved.getReservationId(),
                    resourceId, user.getUserId(), "Your reservation of " + row.getName() + " was approved."));
            return "Reservation #" + saved.getReservationId() + " is " + saved.getStatus() + ".";

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /** Stores the approval request and one step per planned step, so managers see it in the Approvals list. */
    private void createApprovalRequest(int reservationId, ApprovalPlan plan) throws SQLException {
        int approvalId = approvalRequestDAO.createApprovalRequest(reservationId);
        int order = 1;
        for (int i = 0; i < plan.getSteps().size(); i++) {
            approvalStepDAO.addApprovalStep(approvalId, order++, null);
        }
    }

    private String categoryOf(int resourceId) throws SQLException {
        String sql = "SELECT category FROM resource_ext WHERE resource_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, resourceId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getString(1) != null ? result.getString(1) : "STUDY_ROOM";
            }
        }
    }

    private boolean flag(int resourceId, String column) throws SQLException {
        String sql = "SELECT " + column + " FROM resource_ext WHERE resource_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, resourceId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) == 1;
            }
        }
    }

    private ApprovalContext contextFor(User user, ReservationRequest request) throws SQLException {
        boolean trainingRequired = requiresSafetyTraining(request.getResourceId());
        boolean trainingValid = true;
        if (trainingRequired) {
            Prerequisite safety = prerequisiteDAO.getPrerequisiteByName(SAFETY_TRAINING);
            trainingValid = safety != null
                    && userPrereqDAO.hasValidPrerequisite(user.getUserId(), safety.getPrerequisiteId());
        }
        return new ApprovalContext(request.getDurationHours(), ReservationProxy.maxHoursFor(user),
                trainingRequired, trainingValid,
                request.isSafetyReviewNeeded(), request.isAdminApprovalNeeded());
    }

    private boolean requiresSafetyTraining(int resourceId) throws SQLException {
        String sql = "SELECT requires_safety FROM resource_ext WHERE resource_id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, resourceId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) == 1;
            }
        }
    }

    private Reservation findSaved(int userId, int resourceId, LocalDateTime start) throws SQLException {
        Reservation found = null;
        for (Reservation r : reservationDAO.getReservationsByResource(resourceId)) {
            if (r.getUserId() == userId && r.getStartTime().equals(start)) found = r;
        }
        return found;
    }

    private int resourceOf(int reservationId) throws SQLException {
        return reservationResourceDAO.getResourcesByReservation(reservationId).get(0).getResourceId();
    }
}


