package com.campushub.approval;

import com.campushub.database.dao.ReservationDAO;
import com.campushub.database.model.Reservation;
import com.campushub.reservation.strategies.ConflictCheckStrategy;

import java.sql.SQLException;
import java.util.List;

public class AvailabilityHandler extends ApprovalHandler {
    private final ReservationDAO dao;
    private final ConflictCheckStrategy strategy;

    public AvailabilityHandler(ReservationDAO dao, ConflictCheckStrategy strategy) {
        this.dao = dao;
        this.strategy = strategy;
    }

    @Override
    public String stepName() { return "AVAILABILITY"; }

    @Override
    protected ApprovalResult check(ApprovalContext ctx) {
        try {
            List<Reservation> existing = dao.getReservationsByResource(ctx.getResourceId());
            existing.removeIf(r -> r.getReservationId() == ctx.getReservation().getReservationId());
            if (strategy.hasConflict(ctx.getReservation(), existing))
                return ApprovalResult.rejected("Time slot is no longer available");
            return ApprovalResult.passed();
        } catch (SQLException e) {
            return ApprovalResult.rejected("Database error: " + e.getMessage());
        }
    }
}