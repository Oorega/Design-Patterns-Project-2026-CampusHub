package com.campushub.services;

import com.campushub.database.dao.ReservationDAO;
import com.campushub.database.dao.ReservationResourceDAO;
import com.campushub.database.model.Reservation;
import com.campushub.reservation.strategies.ConflictCheckStrategy;
import com.campushub.reservation.strategies.StandardConflictStrategy;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationService {

    private final ReservationDAO reservationDAO;
    private final ReservationResourceDAO reservationResourceDAO = new ReservationResourceDAO();
    private ConflictCheckStrategy conflictStrategy;

    public ReservationService() {
        this.reservationDAO = new ReservationDAO();
        this.conflictStrategy = new StandardConflictStrategy();
    }

    public void setConflictStrategy(ConflictCheckStrategy strategy) {
        this.conflictStrategy = strategy;
    }

    public ReservationDAO getReservationDAO() {
        return reservationDAO;
    }

   
    public boolean makeReservation(int userId, int resourceId, LocalDateTime startTime, 
                                   LocalDateTime endTime, String purpose) {
        try {
            List<Reservation> existing = reservationDAO.getReservationsByResource(resourceId);
            
            Reservation newRes = new Reservation(userId, startTime, endTime, purpose);
            
            if (conflictStrategy.hasConflict(newRes, existing)) {
                System.out.println("Booking failed: Conflict detected.");
                return false;
            }

            int id = reservationDAO.addReservation(userId, startTime, endTime, purpose, "PENDING");
            
            if (id != -1) {
                reservationResourceDAO.addResourceToReservation(id, resourceId);
                newRes.setReservationId(id);
                System.out.println("Reservation created! ID: " + id + " Status: " + newRes.getStatus());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
        return false;
    }

    
    public boolean modifyReservation(Reservation reservation, LocalDateTime newStart, 
                                     LocalDateTime newEnd, String newPurpose, int resourceId) {
        try {
            LocalDateTime oldStart = reservation.getStartTime();
            LocalDateTime oldEnd = reservation.getEndTime();
            
            reservation.setStartTime(newStart);
            reservation.setEndTime(newEnd);

            List<Reservation> existing = reservationDAO.getReservationsByResource(resourceId);
            existing.removeIf(r -> r.getReservationId() == reservation.getReservationId());

            if (conflictStrategy.hasConflict(reservation, existing)) {
                System.out.println("Modification failed: Conflict detected.");
                
                reservation.setStartTime(oldStart);
                reservation.setEndTime(oldEnd);
                return false;
            }

            
            boolean updated = reservationDAO.updateReservation(
                    reservation.getReservationId(), newStart, newEnd, newPurpose);
            
            if (updated) {
                reservation.setPurpose(newPurpose);
            }
            return updated;

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }

   
    public boolean approveReservation(Reservation reservation) {
        try {
            reservation.approve();
            return reservationDAO.updateReservationStatus(reservation.getReservationId(), reservation.getStatus());
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }

   
    public boolean rejectReservation(Reservation reservation) {
        try {
            reservation.reject(); 
            return reservationDAO.updateReservationStatus(reservation.getReservationId(), reservation.getStatus());
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }

  
    public boolean checkInReservation(Reservation reservation) {
        try {
            reservation.checkIn(); 
            return reservationDAO.updateReservationStatus(reservation.getReservationId(), reservation.getStatus());
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }

   
    public boolean cancelReservation(Reservation reservation) {
        try {
            reservation.cancel(); 
            return reservationDAO.updateReservationStatus(reservation.getReservationId(), reservation.getStatus());
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }
}