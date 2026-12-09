package com.campushub.resource;

public class StudyRoomCreator extends ResourceCreator {
    @Override
    public BookableResource createResource(String name) {
        return new StudyRoom(name);
    }
}
