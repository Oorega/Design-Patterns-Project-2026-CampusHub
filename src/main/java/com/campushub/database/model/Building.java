
package com.campushub.database.model;

import java.time.LocalTime;

public class Building {

    private int buildingId;
    private String name;
    private String location;
    private String ownership;
    private LocalTime openingTime;
    private LocalTime closingTime;

    public Building(int buildingId, String name, String location,
                    String ownership, LocalTime openingTime,
                    LocalTime closingTime) {
        this.buildingId = buildingId;
        this.name = name;
        this.location = location;
        this.ownership = ownership;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    public int getBuildingId() {
        return buildingId;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getOwnership() {
        return ownership;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }
}
