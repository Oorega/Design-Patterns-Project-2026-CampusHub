package com.campushub.database;

import com.campushub.services.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * First-run reference data: the five sample accounts, the campus buildings and resources, and the safety trainings.
 * It runs only when the {@code users} table is empty, and it creates no reservations, approvals or notifications —
 * those come from real use of the application. All accounts share the initial password {@value #INITIAL_PASSWORD}.
 */
public final class SampleDataSeeder {

    public static final String INITIAL_PASSWORD = "campus123";

    private SampleDataSeeder() {
    }

    // name, email, university id, phone, user_type, GUI role
    private static final String[][] USERS = {
            {"Nour Hassan", "nour.hassan@campushub.edu", "S-2024-1182", "+20 100 214 5531", "STUDENT", "STUDENT"},
            {"Omar Khaled", "omar.khaled@campushub.edu", "TA-2022-0457", "+20 101 882 7710", "STUDENT", "TEACHING_ASSISTANT"},
            {"Dr. Layla Mansour", "layla.mansour@campushub.edu", "F-1009", "+20 102 410 9984", "FACULTY", "FACULTY"},
            {"Karim Adel", "karim.adel@campushub.edu", "ST-3301", "+20 106 773 2048", "STAFF", "STAFF"},
            {"Salma Fathy", "salma.fathy@campushub.edu", "AD-0001", "+20 109 004 1127", "ADMIN", "ADMINISTRATOR"},
    };

    // name, category, building, location, capacity, opens, closes, owner, approval, safety, accessible, maintenance, features, description
    private static final Object[][] RESOURCES = {
            {"Study Room A1", "STUDY_ROOM", "Central Library", "Floor 1 · Room 101", 6, "08:00", "22:00", "Library Services", false, false, true, false,
                    "Whiteboard,Power outlets,Wi-Fi", "Bright group study room with a large table, ideal for project meetings and exam revision."},
            {"Study Room A2", "STUDY_ROOM", "Central Library", "Floor 1 · Room 102", 4, "08:00", "22:00", "Library Services", false, false, true, false,
                    "Power outlets,Wi-Fi", "Compact room for small teams. Quiet zone rules apply."},
            {"Study Room B3", "STUDY_ROOM", "Central Library", "Floor 2 · Room 203", 8, "08:00", "22:00", "Library Services", false, false, true, false,
                    "Projector,Whiteboard,Power outlets,Wi-Fi", "Larger study room with a wall-mounted display for presentations and group work."},
            {"Quiet Pod 7", "STUDY_ROOM", "Central Library", "Floor 3 · Pod 7", 2, "08:00", "22:00", "Library Services", false, false, false, false,
                    "Power outlets,Wi-Fi", "Sound-insulated pod for focused individual or pair study."},
            {"Chemistry Lab 2", "LABORATORY", "Science Building", "Floor 2 · Lab 204", 24, "09:00", "17:00", "Dept. of Chemistry", true, true, true, false,
                    "Fume hoods,Safety showers,Gas lines,Projector", "Teaching laboratory equipped for wet-chemistry experiments. Completed safety training is mandatory."},
            {"Physics Lab 1", "LABORATORY", "Science Building", "Floor 1 · Lab 112", 20, "09:00", "17:00", "Dept. of Physics", true, true, true, false,
                    "Optics benches,Oscilloscopes,Power outlets", "General physics laboratory with optics benches and measurement instruments."},
            {"Computer Lab C3", "LABORATORY", "Engineering Building", "Floor 3 · Room 310", 30, "08:00", "20:00", "Dept. of Computer Eng.", true, false, true, false,
                    "30 workstations,Dual monitors,Projector,Wi-Fi", "30 workstations with dual monitors and engineering software."},
            {"Electronics Lab", "LABORATORY", "Engineering Building", "Floor 1 · Lab 105", 16, "09:00", "17:00", "Dept. of Electrical Eng.", true, true, false, true,
                    "Soldering stations,Oscilloscopes,Power outlets", "Circuit prototyping lab with soldering stations and signal analyzers."},
            {"Meeting Room M1", "MEETING_ROOM", "Administration Building", "Floor 3 · Room 301", 12, "08:00", "18:00", "Facilities Office", false, false, true, false,
                    "Video conferencing,Projector,Whiteboard,Wi-Fi", "Modern meeting room with video-conferencing equipment."},
            {"Board Room", "MEETING_ROOM", "Administration Building", "Floor 4 · Room 401", 20, "08:00", "18:00", "Facilities Office", true, false, true, false,
                    "Video conferencing,Projector,Catering access", "Executive boardroom for committee meetings and visitors. Requires approval."},
            {"Meeting Room M4", "MEETING_ROOM", "Administration Building", "Floor 3 · Room 304", 8, "08:00", "18:00", "Facilities Office", false, false, true, false,
                    "Whiteboard,Wi-Fi", "Small meeting room for team stand-ups and interviews."},
            {"Lecture Hall L1", "LECTURE_ROOM", "Main Hall", "Ground floor · Hall 1", 150, "08:00", "20:00", "Registrar's Office", true, false, true, false,
                    "Projector,Microphone system,Lecture recording,Wi-Fi", "Tiered lecture hall with recording and hybrid-teaching support."},
            {"Lecture Room 204", "LECTURE_ROOM", "Humanities Building", "Floor 2 · Room 204", 60, "08:00", "20:00", "Registrar's Office", false, false, true, false,
                    "Projector,Whiteboard,Wi-Fi", "Flat-floor classroom for seminars and tutorials."},
            {"Portable Projector #3", "EQUIPMENT", "Media Center", "Equipment desk", 1, "08:00", "17:00", "Media Center", false, false, true, false,
                    "HDMI,Wireless casting,Carry case", "Portable full-HD projector with HDMI and wireless casting. Pick-up at the Media Center desk."},
            {"3D Printer Station", "EQUIPMENT", "Engineering Building", "Makerspace · Bay 2", 1, "09:00", "17:00", "Makerspace", true, true, false, false,
                    "Filament included,Slicer workstation", "FDM 3D printer workstation. Certification and approval are required before use."},
            {"DSLR Camera Kit", "EQUIPMENT", "Media Center", "Equipment desk", 2, "08:00", "17:00", "Media Center", false, false, true, false,
                    "Tripod,Extra lenses,Memory cards", "Camera kits with tripod, lenses and memory cards for projects and events."},
            {"Laptop Cart", "EQUIPMENT", "Engineering Building", "Storage room 12", 20, "08:00", "18:00", "IT Services", false, false, true, false,
                    "20 laptops,Charging cart,Wi-Fi", "Mobile cart with 20 laptops for classroom use."},
    };

    /** Seeds an empty database. Returns true when data was inserted. */
    public static boolean seedIfEmpty() throws SQLException {
        try (Connection c = DatabaseConnection.getInstance().getConnection()) {
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT count(*) FROM users")) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    return false;
                }
            }
            c.setAutoCommit(false);
            try {
                seedUsers(c);
                seedResources(c);
                seedTrainings(c);
                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void seedUsers(Connection c) throws SQLException {
        String hash = PasswordHasher.hash(INITIAL_PASSWORD);
        for (String[] u : USERS) {
            int id;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users (name,email,university_id,phone_number,password_hash,user_type) VALUES (?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, u[0]);
                ps.setString(2, u[1]);
                ps.setString(3, u[2]);
                ps.setString(4, u[3]);
                ps.setString(5, hash);
                ps.setString(6, u[4]);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO user_ext (user_id, role) VALUES (?,?)")) {
                ps.setInt(1, id);
                ps.setString(2, u[5]);
                ps.executeUpdate();
            }
        }
    }

    private static void seedResources(Connection c) throws SQLException {
        for (Object[] r : RESOURCES) {
            String category = (String) r[1];
            boolean equipment = category.equals("EQUIPMENT");
            int buildingId = building(c, (String) r[2], (String) r[5], (String) r[6]);
            int id;
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO resources (name,resource_type,building_id) VALUES (?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, equipment ? "EQUIPMENT" : "ROOM");
                ps.setInt(3, buildingId);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            if (equipment) {
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO equipment (resource_id,equipment_type,description) VALUES (?,?,?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, "Equipment");
                    ps.setString(3, (String) r[13]);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO rooms (resource_id,room_type,capacity,description,accessibility) VALUES (?,?,?,?,?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, label(category));
                    ps.setInt(3, (Integer) r[4]);
                    ps.setString(4, (String) r[13]);
                    ps.setInt(5, (Boolean) r[10] ? 1 : 0);
                    ps.executeUpdate();
                }
            }
            boolean maintenance = (Boolean) r[11];
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO resource_ext (resource_id,category,location,capacity,description,owner,requires_approval,requires_safety,"
                            + "accessible,status,opens,closes,maint_from,maint_to,maint_note) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)")) {
                ps.setInt(1, id);
                ps.setString(2, category);
                ps.setString(3, (String) r[3]);
                ps.setInt(4, (Integer) r[4]);
                ps.setString(5, (String) r[13]);
                ps.setString(6, (String) r[7]);
                ps.setInt(7, (Boolean) r[8] ? 1 : 0);
                ps.setInt(8, (Boolean) r[9] ? 1 : 0);
                ps.setInt(9, (Boolean) r[10] ? 1 : 0);
                ps.setString(10, maintenance ? "MAINTENANCE" : "AVAILABLE");
                ps.setString(11, (String) r[5]);
                ps.setString(12, (String) r[6]);
                ps.setString(13, null);
                ps.setString(14, null);
                ps.setString(15, maintenance ? "Oscilloscope calibration" : "");
                ps.executeUpdate();
            }
            for (String feature : ((String) r[12]).split(",")) {
                try (PreparedStatement ps = c.prepareStatement("INSERT OR IGNORE INTO features (feature_name) VALUES (?)")) {
                    ps.setString(1, feature);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO resource_features (resource_id,feature_id) SELECT ?, feature_id FROM features WHERE feature_name=?")) {
                    ps.setInt(1, id);
                    ps.setString(2, feature);
                    ps.executeUpdate();
                }
            }
        }
    }

    private static String label(String category) {
        return switch (category) {
            case "STUDY_ROOM" -> "Study Room";
            case "LABORATORY" -> "Laboratory";
            case "LECTURE_ROOM" -> "Lecture Room";
            default -> "Meeting Room";
        };
    }

    private static int building(Connection c, String name, String open, String close) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT building_id FROM buildings WHERE name=?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO buildings (name,location,ownership,opening_time,closing_time) VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, name);
            ps.setString(3, "University");
            ps.setString(4, open);
            ps.setString(5, close);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void seedTrainings(Connection c) throws SQLException {
        String[] names = {"Laboratory Safety", "Equipment Handling", "First Aid Basics", "3D Printer Certification"};
        for (String n : names) {
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO prerequisites (prerequisite_name, description) VALUES (?,?)")) {
                ps.setString(1, n);
                ps.setString(2, n + " training");
                ps.executeUpdate();
            }
        }
        // user email, training, status, expiry
        String[][] rows = {
                {"nour.hassan@campushub.edu", "Laboratory Safety", "COMPLETED", "2026-09-02"},
                {"nour.hassan@campushub.edu", "Equipment Handling", "COMPLETED", "2027-06-30"},
                {"nour.hassan@campushub.edu", "3D Printer Certification", "PENDING", null},
                {"omar.khaled@campushub.edu", "Laboratory Safety", "COMPLETED", "2027-09-30"},
                {"omar.khaled@campushub.edu", "Equipment Handling", "COMPLETED", "2027-06-30"},
                {"layla.mansour@campushub.edu", "Laboratory Safety", "COMPLETED", "2027-09-30"},
                {"layla.mansour@campushub.edu", "Equipment Handling", "COMPLETED", "2027-06-30"},
                {"layla.mansour@campushub.edu", "First Aid Basics", "COMPLETED", "2028-01-12"},
                {"karim.adel@campushub.edu", "Equipment Handling", "COMPLETED", "2027-06-30"},
                {"karim.adel@campushub.edu", "First Aid Basics", "COMPLETED", "2028-01-12"},
                {"salma.fathy@campushub.edu", "Laboratory Safety", "COMPLETED", "2027-09-30"},
                {"salma.fathy@campushub.edu", "Equipment Handling", "COMPLETED", "2027-06-30"},
                {"salma.fathy@campushub.edu", "First Aid Basics", "COMPLETED", "2028-01-12"},
        };
        for (String[] row : rows) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO user_prerequisites (user_id, prerequisite_id, completion_date, expiry_date, status) "
                            + "SELECT u.user_id, p.prerequisite_id, ?, ?, ? FROM users u, prerequisites p WHERE u.email=? AND p.prerequisite_name=?")) {
                ps.setString(1, row[3] == null ? null : "2025-09-01");
                ps.setString(2, row[3]);
                ps.setString(3, row[2]);
                ps.setString(4, row[0]);
                ps.setString(5, row[1]);
                ps.executeUpdate();
            }
        }
    }
}
