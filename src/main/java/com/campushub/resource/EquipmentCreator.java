package com.campushub.resource;

public class EquipmentCreator extends ResourceCreator {
    @Override
    public BookableResource createResource(String name) {
        return new EquipmentUnit(name);
    }
}
