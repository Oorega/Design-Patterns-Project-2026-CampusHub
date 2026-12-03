package com.campushub.database.model;

public class User {

    private int userId;
    private String name;
    private String email;
    private String universityId;
    private String phoneNumber;
    private String passwordHash;
    private String userType;
    private String accountStatus;

    public User(int userId, String name, String email,
                String universityId, String phoneNumber,
                String passwordHash, String userType,
                String accountStatus) {

        this.userId = userId;
        this.name = name;
        this.email = email;
        this.universityId = universityId;
        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;
        this.userType = userType;
        this.accountStatus = accountStatus;
    }

    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getUniversityId() { return universityId; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getPasswordHash() { return passwordHash; }
    public String getUserType() { return userType; }
    public String getAccountStatus() { return accountStatus; }
}