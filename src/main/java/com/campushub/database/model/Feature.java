
package com.campushub.database.model;

public class Feature {

    private int featureId;
    private String featureName;

    public Feature(int featureId, String featureName) {
        this.featureId = featureId;
        this.featureName = featureName;
    }

    public int getFeatureId() {
        return featureId;
    }

    public String getFeatureName() {
        return featureName;
    }
}
