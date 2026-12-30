package com.example.studentcrud;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data access to student records keyed by a Long identifier. */
public interface StudentRepository extends JpaRepository<Student, Long> {}
