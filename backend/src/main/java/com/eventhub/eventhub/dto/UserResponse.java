package com.eventhub.eventhub.dto;

import com.eventhub.eventhub.model.enums.Role;

/**
 * Safe user profile DTO returned to the client (never exposes passwordHash).
 */
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private String uid;
    private String phone;
    private String organizationName;
    private String contactPhone;

    public UserResponse() {
    }

    public UserResponse(Long id,
                        String name,
                        String email,
                        Role role,
                        String uid,
                        String phone,
                        String organizationName,
                        String contactPhone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.uid = uid;
        this.phone = phone;
        this.organizationName = organizationName;
        this.contactPhone = contactPhone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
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
