
package com.campushub.database.model;

import java.time.LocalDate;

public class UserPrerequisite {

    private int userId;
    private int prerequisiteId;
    private LocalDate completionDate;
    private LocalDate expiryDate;
    private String status;

    public UserPrerequisite(int userId, int prerequisiteId,
                            LocalDate completionDate,
                            LocalDate expiryDate, String status) {
        this.userId = userId;
        this.prerequisiteId = prerequisiteId;
        this.completionDate = completionDate;
        this.expiryDate = expiryDate;
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public int getPrerequisiteId() {
        return prerequisiteId;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public String getStatus() {
        return status;
    }
}
