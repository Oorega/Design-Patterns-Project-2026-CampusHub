package com.campushub.approval;

import com.campushub.database.dao.ResourcePrerequisiteDAO;
import com.campushub.database.dao.UserPrerequisiteDAO;
import com.campushub.database.model.Prerequisite;

import java.sql.SQLException;

public class EligibilityHandler extends ApprovalHandler {
    private final UserPrerequisiteDAO userPrereqDAO;
    private final ResourcePrerequisiteDAO resourcePrereqDAO;

    public EligibilityHandler(UserPrerequisiteDAO u, ResourcePrerequisiteDAO r) {
        this.userPrereqDAO = u;
        this.resourcePrereqDAO = r;
    }

    @Override
    public String stepName() { return "ELIGIBILITY"; }

    @Override
    protected ApprovalResult check(ApprovalContext ctx) {
        if (ctx.getDurationHours() > ctx.getMaxHoursForRole())
            return ApprovalResult.rejected("Exceeds time limit for your role (" + ctx.getMaxHoursForRole() + "h)");
        try {
            for (Prerequisite p : resourcePrereqDAO.getPrerequisitesByResource(ctx.getResourceId())) {
                if (!userPrereqDAO.hasValidPrerequisite(ctx.getUserId(), p.getPrerequisiteId()))
                    return ApprovalResult.rejected("Missing or expired training: " + p.getPrerequisiteName());
            }
        } catch (SQLException e) {
            return ApprovalResult.rejected("Database error: " + e.getMessage());
        }
        return ApprovalResult.passed();
    }
}