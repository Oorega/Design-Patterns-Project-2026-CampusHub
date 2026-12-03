
package com.campushub.database.model;

public class Resource {

    private int resourceId;
    private String name;
    private String resourceType;
    private Integer buildingId;

    public Resource(int resourceId, String name,
                    String resourceType, Integer buildingId) {
        this.resourceId = resourceId;
        this.name = name;
        this.resourceType = resourceType;
        this.buildingId = buildingId;
    }

    public int getResourceId() {
        return resourceId;
    }

    public String getName() {
        return name;
    }

    public String getResourceType() {
        return resourceType;
    }

    public Integer getBuildingId() {
        return buildingId;
    }
}
