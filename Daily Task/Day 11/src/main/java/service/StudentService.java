
package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Student;
import repository.StudentRepository;

public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        this.repository = repository;
    }

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }

        if (repository.findById(student.getId()).isPresent()) {
            throw new IllegalArgumentException("Student ID already exists");
        }

        repository.save(student);
    }

    public Optional<Student> getStudent(int id) {
        return repository.findById(id);
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(repository.findAll());
    }

    public boolean deleteStudent(int id) {
        return repository.deleteById(id);
    }

    public void updateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }

        if (repository.findById(student.getId()).isEmpty()) {
            throw new IllegalArgumentException("Student not found");
        }

        repository.save(student);
    }
}
