package com.cavelagna.model;


import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Entity
@Table(name = "users",
        uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"))
@Getter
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

    protected User() {
    }

    public User(BigDecimal wage, String name, String email) {
        setWage(wage);
        setName(name);
        setEmail(email);
    }

    public int compareWageTo(User other) {
        Objects.requireNonNull(other, "Target user cannot be null");
        if (this.wage == null && other.wage == null) {
            return 0;
        }
        if (this.wage == null) {
            return -1;
        }
        if (other.wage == null) {
            return 1;
        }
        return this.wage.compareTo(other.wage);
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        User user = (User) object;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Error: The name cannot be empty.");
        }
        if (!name.trim().equals(name)) {
            throw new IllegalArgumentException("Error: The name cannot have spaces at the beginning or at the end.");
        }
        this.name = name;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Error: The email cannot be empty.");
        }
        if (!email.trim().equals(email)) {
            throw new IllegalArgumentException("Error: The email cannot have spaces at the beginning or at the end.");
        }
        if (!email.matches("(?i)^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$")){
            throw new IllegalArgumentException("Error: Invalid email format.");
        }
        this.email = email.toLowerCase();
    }

    public void setWage(BigDecimal wage) {
        if (wage == null || wage.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Error: The salary cannot be negative.");
        }
        this.wage = wage.setScale(2, RoundingMode.HALF_EVEN);
    }

}
