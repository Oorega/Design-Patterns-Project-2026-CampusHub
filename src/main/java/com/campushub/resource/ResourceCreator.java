package com.campushub.resource;

public abstract class ResourceCreator {

    public abstract BookableResource createResource(String name);

    public BookableResource openForBooking(String name) {
        BookableResource resource = createResource(name);
        resource.describe();
        return resource;
    }
}
