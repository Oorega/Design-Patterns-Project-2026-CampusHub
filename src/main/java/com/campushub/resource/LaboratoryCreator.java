package com.campushub.resource;

public class LaboratoryCreator extends ResourceCreator {
    @Override
    public BookableResource createResource(String name) {
        return new Laboratory(name);
    }
}
