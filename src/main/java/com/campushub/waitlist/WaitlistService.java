package com.campushub.waitlist;

import com.campushub.approval.ApprovalResult;
import com.campushub.approval.ApprovalService;
import com.campushub.database.dao.ReservationDAO;
import com.campushub.database.dao.ReservationResourceDAO;
import com.campushub.database.dao.ResourcePrerequisiteDAO;
import com.campushub.database.dao.UserPrerequisiteDAO;
import com.campushub.database.dao.WaitlistDAO;
import com.campushub.database.model.Prerequisite;
import com.campushub.database.model.Reservation;
import com.campushub.database.model.WaitlistEntry;
import com.campushub.services.ReservationService;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class WaitlistService {

    private final WaitlistDAO waitlistDAO = new WaitlistDAO();
    private final ReservationResourceDAO reservationResourceDAO = new ReservationResourceDAO();
    private final UserPrerequisiteDAO userPrereqDAO = new UserPrerequisiteDAO();
    private final ResourcePrerequisiteDAO resourcePrereqDAO = new ResourcePrerequisiteDAO();
    private final ReservationService reservationService;
    private final ReservationDAO reservationDAO;
    private final ApprovalService approvalService;
    private final ReservationEventPublisher publisher = ReservationEventPublisher.getInstance();

    public WaitlistService(ReservationService reservationService, ApprovalService approvalService) {
        this.reservationService = reservationService;
        this.reservationDAO = reservationService.getReservationDAO();
        this.approvalService = approvalService;
    }

    public int join(int userId, int resourceId, LocalDateTime start, LocalDateTime end) throws SQLException {
        for (WaitlistEntry w : waitlistDAO.getWaitlistByResourceAndTime(resourceId, start, end)) {
            if (w.getUserId() == userId) return -1;
        }
        return waitlistDAO.joinWaitlist(userId, resourceId, start, end);
    }

    public boolean leave(int waitlistId) throws SQLException {
        return waitlistDAO.cancelWaitlistEntry(waitlistId);
    }

    public boolean offerNext(int resourceId, LocalDateTime start, LocalDateTime end) throws SQLException {
        for (WaitlistEntry w : waitlistDAO.getWaitlistByResourceAndTime(resourceId, start, end)) {
            if (isEligible(w.getUserId(), resourceId)) {
                waitlistDAO.updateWaitlistStatus(w.getWaitlistId(), "OFFERED");
                publisher.publish(new ReservationEvent(EventType.WAITLIST_OFFER, 0, resourceId, w.getUserId(),
                        "A slot is available for you. Please accept the offer."));
                return true;
            }
        }
        return false;
    }

    public boolean accept(int waitlistId) throws SQLException {
        WaitlistEntry w = waitlistDAO.getWaitlistEntryById(waitlistId);
        if (w == null || !"OFFERED".equals(w.getStatus())) return false;

        int id = reservationDAO.addReservation(w.getUserId(), w.getStartTime(), w.getEndTime(),
                "Waitlist booking", "PENDING");
        if (id == -1) return false;

        reservationResourceDAO.addResourceToReservation(id, w.getResourceId());
        Reservation res = reservationDAO.getReservationById(id);
        ApprovalResult result = approvalService.submit(res);

        if (result.getStatus() == ApprovalResult.Status.REJECTED) {
            waitlistDAO.updateWaitlistStatus(waitlistId, "EXPIRED");
            offerNext(w.getResourceId(), w.getStartTime(), w.getEndTime());
            return false;
        }
        waitlistDAO.updateWaitlistStatus(waitlistId, "FULFILLED");
        return true;
    }

    public boolean decline(int waitlistId) throws SQLException {
        WaitlistEntry w = waitlistDAO.getWaitlistEntryById(waitlistId);
        if (w == null || !"OFFERED".equals(w.getStatus())) return false;
        waitlistDAO.updateWaitlistStatus(waitlistId, "EXPIRED");
        offerNext(w.getResourceId(), w.getStartTime(), w.getEndTime());
        return true;
    }

    public boolean cancelAndRelease(Reservation res) throws SQLException {
        int resourceId = resourceIdOf(res);
        boolean cancelled = reservationService.cancelReservation(res);
        if (!cancelled) return false;
        publisher.publish(new ReservationEvent(EventType.RESERVATION_CANCELLED, res.getReservationId(),
                resourceId, res.getUserId(), "Your reservation was cancelled."));
        publisher.publish(new ReservationEvent(EventType.SLOT_RELEASED, res.getReservationId(),
                resourceId, res.getUserId(), "Slot released."));
        return true;
    }

    private boolean isEligible(int userId, int resourceId) throws SQLException {
        for (Prerequisite p : resourcePrereqDAO.getPrerequisitesByResource(resourceId)) {
            if (!userPrereqDAO.hasValidPrerequisite(userId, p.getPrerequisiteId())) return false;
        }
        return true;
    }

    private int resourceIdOf(Reservation res) throws SQLException {
        return reservationResourceDAO.getResourcesByReservation(res.getReservationId()).get(0).getResourceId();
    }
}