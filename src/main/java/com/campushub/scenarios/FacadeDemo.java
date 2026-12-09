package com.campushub.scenarios;

import com.campushub.database.DatabaseInitializer;
import com.campushub.database.SampleDataSeeder;
import com.campushub.database.SchemaExtensions;
import com.campushub.database.dao.ResourceDAO;
import com.campushub.database.dao.UserDAO;
import com.campushub.database.model.Resource;
import com.campushub.database.model.User;
import com.campushub.services.CampusHubFacade;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class FacadeDemo {

    public static void main(String[] args) throws Exception {
        new DatabaseInitializer().initializeDatabase();
        SchemaExtensions.apply();
        SampleDataSeeder.seedIfEmpty();

        CampusHubFacade campus = new CampusHubFacade();
        UserDAO users = new UserDAO();
        User nour = users.getUserByEmail("nour.hassan@campushub.edu");   // student, safety training expired
        User omar = users.getUserByEmail("omar.khaled@campushub.edu");   // valid safety training
        LocalDateTime tomorrow10 = LocalDate.now().plusDays(1).atTime(LocalTime.of(10, 0));

        int studyRoom = idOf("Study Room A1");
        int chemLab = idOf("Chemistry Lab 2");
        int projector = idOf("Portable Projector #3");

        System.out.println("\n--- 1. Factory + Builder + Chain: student books a study room");
        System.out.println(campus.bookStudyRoom(nour, studyRoom, tomorrow10));

        System.out.println("\n--- 2. Strategy: same slot again -> conflict, then join the waitlist");
        System.out.println(campus.bookStudyRoom(omar, studyRoom, tomorrow10));
        System.out.println(campus.joinWaitlist(omar, studyRoom, tomorrow10, tomorrow10.plusHours(1)));

        System.out.println("\n--- 3. Chain of Responsibility: expired safety training is rejected");
        System.out.println(campus.bookLab(nour, chemLab, tomorrow10));

        System.out.println("\n--- 4. Chain of Responsibility: valid training -> PENDING for review + approval");
        System.out.println(campus.bookLab(omar, chemLab, tomorrow10));

        System.out.println("\n--- 5. Equipment loan");
        System.out.println(campus.borrowEquipment(nour, projector, tomorrow10));

        System.out.println("\n--- 6. Adapter: export the study room booking to the external calendar");
        int firstReservation = 1;
        System.out.println(campus.exportToCalendar(firstReservation));

        System.out.println("\n--- 7. Observer: cancelling frees the slot and offers it to the waitlist");
        System.out.println(campus.cancelReservation(firstReservation));
    }

    private static int idOf(String name) throws Exception {
        for (Resource r : new ResourceDAO().getAllResources()) {
            if (r.getName().equals(name)) return r.getResourceId();
        }
        throw new IllegalStateException("Resource not found: " + name);
    }
}
