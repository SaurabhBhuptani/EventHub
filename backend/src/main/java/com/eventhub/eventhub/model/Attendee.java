package com.eventhub.eventhub.model;

import com.eventhub.eventhub.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Attendee user who discovers events, holds a permanent UID, and books/receives tickets.
 *
 * // OOAD: Generalization (JOINED Inheritance subclass of User)
 */
@Entity
@Table(name = "attendees")
public class Attendee extends User {

    @Column(nullable = false, unique = true, length = 12)
    private String uid;

    @Column(nullable = false, length = 20)
    private String phone;

    public Attendee() {
        super();
    }

    public Attendee(String name, String email, String passwordHash, String uid, String phone) {
        super(name, email, passwordHash, Role.ATTENDEE);
        this.uid = uid;
        this.phone = phone;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
