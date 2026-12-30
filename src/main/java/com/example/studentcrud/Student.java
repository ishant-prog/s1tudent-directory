package com.example.studentcrud;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/** A student record with a generated identifier, name, email address and course. */
@Entity
@Table(name = "students")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;
    @Column(nullable = false)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email is too long")
    private String email;
    @NotBlank(message = "Course is required")
    @Size(max = 100, message = "Course must be at most 100 characters")
    private String course;

    /** Creates a Student instance. */
    public Student() {}

    /** Creates a Student instance. */
    public Student(String name, String email, String course) {
        this.name = name; this.email = email; this.course = course;
    }

    /** Returns the student id. */
    public Long getId() { return id; }

    /** Sets the student id. */
    public void setId(Long id) { this.id = id; }

    /** Returns the student name. */
    public String getName() { return name; }

    /** Sets the student name. */
    public void setName(String name) { this.name = name; }

    /** Returns the student email. */
    public String getEmail() { return email; }

    /** Sets the student email. */
    public void setEmail(String email) { this.email = email; }

    /** Returns the student course. */
    public String getCourse() { return course; }

    /** Sets the student course. */
    public void setCourse(String course) { this.course = course; }
}
