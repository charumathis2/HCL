
package com.hcl.studentmanagement.controller;

import com.hcl.studentmanagement.dto.StudentRequest;
import com.hcl.studentmanagement.dto.StudentResponse;
import com.hcl.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // GET all students
    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    // GET student by ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    // POST - Create student
    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(
            @Valid @RequestBody StudentRequest request) {

        StudentResponse createdStudent =
                studentService.createStudent(request);

        URI location = URI.create("/api/students/" + createdStudent.id());

        return ResponseEntity
                .created(location)
                .body(createdStudent);
    }

    // PUT - Update complete student
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request) {

        return ResponseEntity.ok(
                studentService.updateStudent(id, request));
    }

    // PATCH - Partially update student
    @PatchMapping("/{id}")
    public ResponseEntity<StudentResponse> patchStudent(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {

        StudentRequest request = new StudentRequest(
                (String) updates.get("name"),
                (String) updates.get("email"),
                updates.get("age") == null ? null
                        : ((Number) updates.get("age")).intValue(),
                (String) updates.get("department")
        );

        return ResponseEntity.ok(
                studentService.patchStudent(id, request));
    }

    // DELETE - Delete student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }
}
