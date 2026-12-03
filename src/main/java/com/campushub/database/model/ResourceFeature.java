
package com.campushub.database.model;

public class ResourceFeature {

    private int resourceId;
    private int featureId;

    public ResourceFeature(int resourceId, int featureId) {
        this.resourceId = resourceId;
        this.featureId = featureId;
    }

    public int getResourceId() {
        return resourceId;
    }

    public int getFeatureId() {
        return featureId;
    }
}
