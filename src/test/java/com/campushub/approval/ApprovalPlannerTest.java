
package com.campushub.approval;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApprovalPlannerTest {

    private final ApprovalPlanner planner = new ApprovalPlanner();

    @Test
    void approvesWhenNoApprovalIsRequired() {
        ApprovalContext context = new ApprovalContext(
                1, 2, false, true, false, false
        );

        ApprovalPlan plan = planner.plan(context);

        assertFalse(plan.isRejected());
        assertFalse(plan.needsApproval());
        assertTrue(plan.getSteps().isEmpty());
    }

    @Test
    void rejectsWhenDurationExceedsRoleLimit() {
        ApprovalContext context = new ApprovalContext(
                3, 2, false, true, false, false
        );

        ApprovalPlan plan = planner.plan(context);

        assertTrue(plan.isRejected());
        assertTrue(plan.getRejection().contains("time limit"));
    }

    @Test
    void rejectsWhenRequiredTrainingIsInvalid() {
        ApprovalContext context = new ApprovalContext(
                1, 3, true, false, false, false
        );

        ApprovalPlan plan = planner.plan(context);

        assertTrue(plan.isRejected());
        assertTrue(plan.getRejection().contains("safety training"));
    }

    @Test
    void requiresSafetyReviewOnly() {
        ApprovalContext context = new ApprovalContext(
                1, 3, false, true, true, false
        );

        ApprovalPlan plan = planner.plan(context);

        assertFalse(plan.isRejected());
        assertTrue(plan.needsApproval());
        assertEquals(List.of("SAFETY_REVIEW"), plan.getSteps());
    }

    @Test
    void requiresAdminApprovalOnly() {
        ApprovalContext context = new ApprovalContext(
                1, 3, false, true, false, true
        );

        ApprovalPlan plan = planner.plan(context);

        assertFalse(plan.isRejected());
        assertTrue(plan.needsApproval());
        assertEquals(List.of("ADMIN_APPROVAL"), plan.getSteps());
    }

    @Test
    void requiresSafetyReviewBeforeAdminApproval() {
        ApprovalContext context = new ApprovalContext(
                1, 3, false, true, true, true
        );

        ApprovalPlan plan = planner.plan(context);

        assertFalse(plan.isRejected());
        assertEquals(
                List.of("SAFETY_REVIEW", "ADMIN_APPROVAL"),
                plan.getSteps()
        );
    }

    @Test
    void validTrainingAllowsPlanningToContinue() {
        ApprovalContext context = new ApprovalContext(
                1, 3, true, true, false, true
        );

        ApprovalPlan plan = planner.plan(context);

        assertFalse(plan.isRejected());
        assertEquals(List.of("ADMIN_APPROVAL"), plan.getSteps());
    }
}
