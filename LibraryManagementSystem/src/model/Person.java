package model;

import java.time.LocalDate;

public abstract class Person {
    protected int id;
    protected String name;
    protected String email;
    protected String phone;
    protected LocalDate registrationDate;

    public Person(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.registrationDate = LocalDate.now();
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public abstract String getDisplayInfo();

    @Override
    public String toString() {
        return String.format("ID: %d, Name: %s, Email: %s, Phone: %s",
                id, name, email, phone);
    }
}