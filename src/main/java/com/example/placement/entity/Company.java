package com.example.placement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "companies")
public class Company {
    @Id
    private Long id; // same as user id
    private String name;
    private String description;
    private String website;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
