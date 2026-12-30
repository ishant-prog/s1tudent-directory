package com.example.studentcrud;

/** Signals that a requested student does not exist. */
public class StudentNotFoundException extends RuntimeException {

    /** Creates a StudentNotFoundException instance. */
    public StudentNotFoundException(Long id) {
        super("Student not found with id: " + id);
    }
}
