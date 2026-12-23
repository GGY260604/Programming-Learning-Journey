package com.example.jpanotes.c02_entity_mapping;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

/**
 * Chapter 2 — Student entity mapped to the MySQL table {@code students}.
 *
 * GENERATED ID vs ASSIGNED ID (important design choice):
 * - Generated ID (used here):
 *     @Id + @GeneratedValue(strategy = GenerationType.IDENTITY)
 *     The database assigns {@code id} via AUTO_INCREMENT when inserting a row.
 *     Great for surrogate keys that never change even if a student's email or matric number changes.
 * - Assigned ID (alternative pattern):
 *     If you used {@code matricNo} itself as @Id and OMITTED @GeneratedValue, your Java code
 *     would assign the ID before calling save().
 *     PITFALL with assigned IDs + Spring Data JPA:
 *     When save(entity) sees a non-null ID, SimpleJpaRepository assumes the row might already
 *     exist and calls merge() (extra SELECT before INSERT!) unless you implement Persistable<ID>.
 *
 * Keeping {@code id} as a generated surrogate PK while marking {@code matricNo} and {@code email}
 * as {@code unique = true, nullable = false} gives both clean JPA behavior and real-world
 * business-key uniqueness enforced by MySQL.
 */
@Entity
@Table(name = "students")
public class F03_Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "matric_no", nullable = false, unique = true, length = 20)
    private String matricNo;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    /** Required protected no-arg constructor for JPA reflection & proxies. */
    protected F03_Student() {
    }

    public F03_Student(String matricNo, String fullName, String email) {
        this.matricNo = Objects.requireNonNull(matricNo, "matricNo must not be null").trim();
        this.fullName = Objects.requireNonNull(fullName, "fullName must not be null").trim();
        this.email = Objects.requireNonNull(email, "email must not be null").trim();
    }

    public Long getId() {
        return id;
    }

    public String getMatricNo() {
        return matricNo;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof F03_Student other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "F03_Student{id=" + id + ", matricNo='" + matricNo + "', fullName='" + fullName + "'}";
    }
}
