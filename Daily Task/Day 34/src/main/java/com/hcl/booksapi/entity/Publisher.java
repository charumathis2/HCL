
package com.hcl.booksapi.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "publishers",
    indexes = {
        @Index(name = "idx_publishers_email", columnList = "email")
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_publishers_email",
            columnNames = "email"
        )
    }
)
public class Publisher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String city;

    public Publisher() {}

    public Publisher(String name, String email, String city) {
        this.name = name;
        this.email = email;
        this.city = city;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
