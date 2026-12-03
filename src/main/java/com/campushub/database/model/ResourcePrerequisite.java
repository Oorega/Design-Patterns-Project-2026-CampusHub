
package com.campushub.database.model;

public class ResourcePrerequisite {

    private int resourceId;
    private int prerequisiteId;

    public ResourcePrerequisite(int resourceId, int prerequisiteId) {
        this.resourceId = resourceId;
        this.prerequisiteId = prerequisiteId;
    }

    public int getResourceId() {
        return resourceId;
    }

    public int getPrerequisiteId() {
        return prerequisiteId;
    }
}
