package com.example.studentcrud;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Exposes student CRUD operations under /api/students. Invalid submissions return HTTP 400. */
@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRepository repository;

    /** Creates a StudentController instance. */
    public StudentController(StudentRepository repository) { this.repository = repository; }

    /** Lists every stored student. */
    @GetMapping public List<Student> all() { return repository.findAll(); }

    /** Looks up one student or raises StudentNotFoundException. */
    @GetMapping("/{id}") public Student one(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    /** Validates and inserts a student with a server-generated ID. */
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Student create(@Valid @RequestBody Student student) {
        student.setId(null); return repository.save(student);
    }

    /** Replaces the editable fields of the selected student. */
    @PutMapping("/{id}") public Student update(@PathVariable Long id, @Valid @RequestBody Student input) {
        Student student = one(id);
        student.setName(input.getName()); student.setEmail(input.getEmail()); student.setCourse(input.getCourse());
        return repository.save(student);
    }

    /** Removes one student and returns HTTP 204. */
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { repository.delete(one(id)); }
}
