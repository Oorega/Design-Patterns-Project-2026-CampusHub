package com.campushub.waitlist;

import com.campushub.database.dao.ResourceDAO;
import com.campushub.database.dao.ResourcePrerequisiteDAO;
import com.campushub.database.dao.UserPrerequisiteDAO;
import com.campushub.database.dao.WaitlistDAO;
import com.campushub.database.model.Prerequisite;
import com.campushub.database.model.Resource;
import com.campushub.database.model.WaitlistEntry;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class WaitlistService {

    private final WaitlistDAO waitlistDAO = new WaitlistDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final UserPrerequisiteDAO userPrereqDAO = new UserPrerequisiteDAO();
    private final ResourcePrerequisiteDAO resourcePrereqDAO = new ResourcePrerequisiteDAO();
    private final ReservationEventPublisher publisher = ReservationEventPublisher.getInstance();

    public boolean offerNext(int resourceId, LocalDateTime start, LocalDateTime end) throws SQLException {
        for (WaitlistEntry w : waitlistDAO.getWaitingOverlapping(resourceId, start, end)) {
            if (isEligible(w.getUserId(), resourceId)) {
                waitlistDAO.updateWaitlistStatus(w.getWaitlistId(), "NOTIFIED");
                publisher.publish(new ReservationEvent(EventType.WAITLIST_OFFER, 0, resourceId, w.getUserId(),
                        describe(resourceId, start) + " is free again. Reserve it before someone else does."));
                return true;
            }
        }
        return false;
    }

    private String describe(int resourceId, LocalDateTime start) throws SQLException {
        Resource resource = resourceDAO.getResourceById(resourceId);
        String name = resource == null ? "The resource" : resource.getName();
        return name + " on " + start.toLocalDate();
    }

    private boolean isEligible(int userId, int resourceId) throws SQLException {
        for (Prerequisite p : resourcePrereqDAO.getPrerequisitesByResource(resourceId)) {
            if (!userPrereqDAO.hasValidPrerequisite(userId, p.getPrerequisiteId())) return false;
        }
        return true;
    }
}