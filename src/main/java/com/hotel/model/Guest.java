package com.hotel.model;

public class Guest {
    private int guestId;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private String address;
    private String nationality;
    private String idProofType;
    private String idProofNumber;

    // Constructor for NEW guests (no guestId yet)
    public Guest(String firstName, String lastName, String phone, String email,
                 String address, String nationality, String idProofType, String idProofNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.nationality = nationality;
        this.idProofType = idProofType;
        this.idProofNumber = idProofNumber;
    }

    // Constructor for EXISTING guests (with guestId)
    public Guest(int guestId, String firstName, String lastName, String phone, String email,
                 String address, String nationality, String idProofType, String idProofNumber) {
        this(firstName, lastName, phone, email, address, nationality, idProofType, idProofNumber);
        this.guestId = guestId;
    }

    // Getters
    public int getGuestId() { return guestId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getNationality() { return nationality; }
    public String getIdProofType() { return idProofType; }
    public String getIdProofNumber() { return idProofNumber; }

    // Setters
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public void setIdProofType(String idProofType) { this.idProofType = idProofType; }
    public void setIdProofNumber(String idProofNumber) { this.idProofNumber = idProofNumber; }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (" + guestId + ")";
    }
    public String getFullName() {
        return firstName + " " + lastName;
    }
}


