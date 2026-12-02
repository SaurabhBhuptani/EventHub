package com.eventhub.eventhub.model;

import com.eventhub.eventhub.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Organizer user representing a department, club, or faculty host that publishes events.
 *
 * // OOAD: Generalization (JOINED Inheritance subclass of User)
 */
@Entity
@Table(name = "organizers")
public class Organizer extends User {

    @Column(name = "organization_name", nullable = false, length = 160)
    private String organizationName;

    @Column(name = "contact_phone", nullable = false, length = 20)
    private String contactPhone;

    public Organizer() {
        super();
    }

    public Organizer(String name, String email, String passwordHash, String organizationName, String contactPhone) {
        super(name, email, passwordHash, Role.ORGANIZER);
        this.organizationName = organizationName;
        this.contactPhone = contactPhone;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
}
