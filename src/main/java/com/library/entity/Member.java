package com.library.entity;

import java.time.LocalDate;

/**
 * A registered library reader who can borrow books.
 */
public class Member extends BaseEntity {

    private String fullName;
    private String email;
    private String phone;
    private LocalDate registrationDate;
    private boolean active;

    public Member() {
    }

    public Member(long id, String fullName, String email, String phone,
                  LocalDate registrationDate, boolean active) {
        super(id);
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.registrationDate = registrationDate;
        this.active = active;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Member{id=" + getId() + ", fullName='" + fullName + "', email='" + email
                + "', phone='" + phone + "', registered=" + registrationDate + ", active=" + active + '}';
    }
}
