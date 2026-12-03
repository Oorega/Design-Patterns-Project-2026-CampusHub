
package com.campushub.database.model;

public class Prerequisite {

    private int prerequisiteId;
    private String prerequisiteName;
    private String description;

    public Prerequisite(int prerequisiteId, String prerequisiteName,
                        String description) {
        this.prerequisiteId = prerequisiteId;
        this.prerequisiteName = prerequisiteName;
        this.description = description;
    }

    public int getPrerequisiteId() {
        return prerequisiteId;
    }

    public String getPrerequisiteName() {
        return prerequisiteName;
    }

    public String getDescription() {
        return description;
    }
}
