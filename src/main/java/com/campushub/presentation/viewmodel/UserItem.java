package com.campushub.presentation.viewmodel;

import java.util.List;

/** UI-only view model of a user account. The Accounts module will provide the real entity. */
public record UserItem(
        String id,
        String universityId,
        String name,
        String email,
        String phone,
        Role role,
        UserStatus status,
        List<TrainingRecord> trainings) {

    public String initials() {
        String[] parts = name.replace("Dr. ", "").trim().split("\\s+");
        String first = parts.length > 0 && !parts[0].isEmpty() ? parts[0].substring(0, 1) : "?";
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    public boolean hasValidTraining(String trainingName) {
        return trainings.stream().anyMatch(t -> t.valid() && t.name().equalsIgnoreCase(trainingName));
    }

    public UserItem withStatus(UserStatus newStatus) {
        return new UserItem(id, universityId, name, email, phone, role, newStatus, trainings);
    }

    public UserItem withProfile(String newName, String newEmail, String newPhone) {
        return new UserItem(id, universityId, newName, newEmail, newPhone, role, status, trainings);
    }
}
