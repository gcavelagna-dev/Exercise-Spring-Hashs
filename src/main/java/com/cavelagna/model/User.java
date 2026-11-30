package com.cavelagna.model;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal wage;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    protected User(){}

    public User(BigDecimal wage, String name, String email) {
        setWage(wage);
        setName(name);
        setEmail(email);
    }

    public void setName(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Error: The name cannot be empty.");
        }
        if (!name.trim().equals(name)) {
            throw new IllegalArgumentException("Error: The name cannot have spaces at the beginning or at the end.");
        }
        this.name = name;
    }

    public void setEmail(String email) {
        if (email.isBlank()) {
            throw new IllegalArgumentException("Error: The email cannot be empty.");
        }
        if (!email.trim().equals(email)) {
            throw new IllegalArgumentException("Error: The email cannot have spaces at the beginning or at the end.");
        }
        this.email = email;
    }

    public void setWage(BigDecimal wage) {
        if (wage == null || wage.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Error: The salary cannot be zero or negative.");
        }
        if (wage != null) {
            this.wage = wage.setScale(2, RoundingMode.HALF_EVEN);
        }
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getWage() {
        return wage;
    }

    public Long getId() {
        return id;
    }
}
