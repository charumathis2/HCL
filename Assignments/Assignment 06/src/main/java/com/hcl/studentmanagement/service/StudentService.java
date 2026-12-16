
package com.hcl.studentmanagement.service;

import com.hcl.studentmanagement.dto.StudentRequest;
import com.hcl.studentmanagement.dto.StudentResponse;
import com.hcl.studentmanagement.entity.Student;
import com.hcl.studentmanagement.exception.StudentNotFoundException;
import com.hcl.studentmanagement.mapper.StudentMapper;
import com.hcl.studentmanagement.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Get all students
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(StudentMapper::toResponse)
                .toList();
    }

    // Get student by ID
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(
                                "Student not found with ID: " + id));

        return StudentMapper.toResponse(student);
    }

    // Create student
    public StudentResponse createStudent(StudentRequest request) {
        if (studentRepository.existsByEmail(request.email())) {
            throw new RuntimeException(
                    "Email already exists: " + request.email());
        }

        Student student = StudentMapper.toEntity(request);
        Student savedStudent = studentRepository.save(student);

        return StudentMapper.toResponse(savedStudent);
    }

    // Update complete student details
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(
                                "Student not found with ID: " + id));

        if (!student.getEmail().equals(request.email())
                && studentRepository.existsByEmail(request.email())) {
            throw new RuntimeException(
                    "Email already exists: " + request.email());
        }

        student.setName(request.name());
        student.setEmail(request.email());
        student.setAge(request.age());
        student.setDepartment(request.department());

        Student updatedStudent = studentRepository.save(student);

        return StudentMapper.toResponse(updatedStudent);
    }

    // Partially update student details
    public StudentResponse patchStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(
                                "Student not found with ID: " + id));

        if (request.name() != null) {
            student.setName(request.name());
        }

        if (request.email() != null) {
            if (!student.getEmail().equals(request.email())
                    && studentRepository.existsByEmail(request.email())) {
                throw new RuntimeException(
                        "Email already exists: " + request.email());
            }
            student.setEmail(request.email());
        }

        if (request.age() != null) {
            student.setAge(request.age());
        }

        if (request.department() != null) {
            student.setDepartment(request.department());
        }

        return StudentMapper.toResponse(
                studentRepository.save(student));
    }

    // Delete student
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(
                    "Student not found with ID: " + id);
        }

        studentRepository.deleteById(id);
    }
}
