package com.campushub.approval;

import com.campushub.database.dao.*;
import com.campushub.database.model.*;
import com.campushub.reservation.strategies.StandardConflictStrategy;
import com.campushub.services.ReservationService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ApprovalService {

    private static final Map<String, Integer> ORDER = Map.of("SAFETY_REVIEW", 3, "ADMIN_APPROVAL", 4);
    private static final Map<Integer, String> NAME = Map.of(3, "SAFETY_REVIEW", 4, "ADMIN_APPROVAL");

    private final ReservationService reservationService;
    private final ReservationDAO reservationDAO;
    private final ReservationResourceDAO reservationResourceDAO = new ReservationResourceDAO();
    private final ApprovalRequestDAO approvalRequestDAO = new ApprovalRequestDAO();
    private final ApprovalStepDAO approvalStepDAO = new ApprovalStepDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final ApprovalHandler chain;

    public ApprovalService(ReservationService reservationService) {
        this.reservationService = reservationService;
        this.reservationDAO = reservationService.getReservationDAO();

        ApprovalHandler eligibility =
                new EligibilityHandler(new UserPrerequisiteDAO(), new ResourcePrerequisiteDAO());
        eligibility.setNext(new AvailabilityHandler(reservationDAO, new StandardConflictStrategy()))
                   .setNext(new SafetyReviewHandler())
                   .setNext(new AdminApprovalHandler());
        this.chain = eligibility;
    }

    public ApprovalResult submit(Reservation res) throws SQLException {
        ApprovalContext ctx = buildContext(res);
        int approvalId = approvalRequestDAO.createApprovalRequest(res.getReservationId());
        return apply(chain.handle(ctx), res, approvalId);
    }

    public ApprovalResult review(int stepId, int reviewerId, boolean approve) throws SQLException {
        ApprovalStep step = approvalStepDAO.getStepById(stepId);
        if (step == null || !"PENDING".equals(step.getStatus()))
            throw new IllegalStateException("Step is not pending");

        ApprovalRequest req = approvalRequestDAO.getApprovalById(step.getApprovalId());
        Reservation res = reservationDAO.getReservationById(req.getReservationId());

        approvalStepDAO.assignApprover(stepId, reviewerId);

        if (!approve) {
            approvalStepDAO.rejectStep(stepId);
            return apply(ApprovalResult.rejected("Rejected by reviewer"), res, req.getApprovalId());
        }
        approvalStepDAO.approveStep(stepId);
        ApprovalResult next = chain.resumeAfter(NAME.get(step.getStepOrder()), buildContext(res));
        return apply(next, res, req.getApprovalId());
    }

    private ApprovalResult apply(ApprovalResult r, Reservation res, int approvalId) throws SQLException {
        switch (r.getStatus()) {
            case PASSED -> {
                if ("PENDING".equals(res.getStatus())) reservationService.approveReservation(res);
                approvalRequestDAO.updateApprovalStatus(approvalId, "APPROVED");
            }
            case REJECTED -> {
                if ("PENDING".equals(res.getStatus())) reservationService.rejectReservation(res);
                approvalRequestDAO.updateApprovalStatus(approvalId, "REJECTED");
            }
            case PENDING -> approvalStepDAO.addApprovalStep(approvalId, ORDER.get(r.getStoppedAt()), null);
        }
        return r;
    }

    private ApprovalContext buildContext(Reservation res) throws SQLException {
        List<ReservationResource> links = reservationResourceDAO.getResourcesByReservation(res.getReservationId());
        if (links.isEmpty())
            throw new IllegalStateException("Reservation " + res.getReservationId() + " has no resource linked");

        int resourceId = links.get(0).getResourceId();
        User user = userDAO.getUserById(res.getUserId());
        Resource resource = resourceDAO.getResourceById(resourceId);

        String type = resource.getResourceType().toUpperCase();
        boolean lab = type.contains("LAB");
        boolean needsAdmin = type.contains("EQUIPMENT");

        return new ApprovalContext(res, user.getUserId(), resourceId, lab, needsAdmin,
                maxHoursFor(user.getUserType()));
    }

    private int maxHoursFor(String userType) {
        return switch (userType.toUpperCase()) {
            case "FACULTY", "ADMIN" -> 8;
            case "STAFF", "TA" -> 4;
            default -> 2;
        };
    }
}