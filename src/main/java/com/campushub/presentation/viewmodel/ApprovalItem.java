package com.campushub.presentation.viewmodel;

import com.campushub.presentation.util.Formats;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** UI-only view model of an approval request. The Approvals module will provide the real entity. */
public record ApprovalItem(
        String id,
        String reservationId,
        String requesterName,
        String requesterId,
        Role requesterRole,
        String requesterEmail,
        String resourceName,
        ResourceType resourceType,
        String building,
        LocalDate date,
        LocalTime start,
        LocalTime end,
        String purpose,
        int attendees,
        boolean safetyRequired,
        boolean safetyTrainingComplete,
        int stage,
        int totalStages,
        String stageName,
        ApprovalState state,
        LocalDateTime submittedAt,
        List<String> history) {

    public String timeRange() {
        return Formats.range(start, end);
    }

    public String stageLabel() {
        return "Stage " + stage + " of " + totalStages + " · " + stageName;
    }

    public ApprovalItem withDecision(ApprovalState newState, String historyLine) {
        List<String> updated = new ArrayList<>(history);
        updated.add(historyLine);
        return new ApprovalItem(id, reservationId, requesterName, requesterId, requesterRole, requesterEmail,
                resourceName, resourceType, building, date, start, end, purpose, attendees, safetyRequired,
                safetyTrainingComplete, stage, totalStages, stageName, newState, submittedAt, List.copyOf(updated));
    }
}
