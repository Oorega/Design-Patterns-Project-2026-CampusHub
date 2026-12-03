
package com.campushub.database.model;

public class Equipment {

    private int resourceId;
    private String equipmentType;
    private String description;

    public Equipment(int resourceId, String equipmentType, String description) {
        this.resourceId = resourceId;
        this.equipmentType = equipmentType;
        this.description = description;
    }

    public int getResourceId() {
        return resourceId;
    }

    public String getEquipmentType() {
        return equipmentType;
    }

    public String getDescription() {
        return description;
    }
}
