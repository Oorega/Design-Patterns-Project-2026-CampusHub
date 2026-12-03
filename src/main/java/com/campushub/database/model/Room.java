
package com.campushub.database.model;

public class Room {

    private int resourceId;
    private String roomType;
    private Integer floor;
    private int capacity;
    private String description;
    private boolean accessible;

    public Room(int resourceId, String roomType, Integer floor,
                int capacity, String description, boolean accessible) {
        this.resourceId = resourceId;
        this.roomType = roomType;
        this.floor = floor;
        this.capacity = capacity;
        this.description = description;
        this.accessible = accessible;
    }

    public int getResourceId() {
        return resourceId;
    }

    public String getRoomType() {
        return roomType;
    }

    public Integer getFloor() {
        return floor;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getDescription() {
        return description;
    }

    public boolean isAccessible() {
        return accessible;
    }
}
