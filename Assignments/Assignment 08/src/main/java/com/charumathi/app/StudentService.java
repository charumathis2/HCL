
package com.charumathi.app;

import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeCalculator gradeCalculator;

    public StudentService(
            StudentRepository studentRepository,
            GradeCalculator gradeCalculator) {
        this.studentRepository = studentRepository;
        this.gradeCalculator = gradeCalculator;
    }

    public Student addStudent(Student student) {
        if (student.getName() == null || student.getName().isBlank()) {
            throw new IllegalArgumentException("Student name is required");
        }

        student.setGrade(
                gradeCalculator.calculateGrade(student.getMarks())
        );

        return studentRepository.save(student);
    }

    public Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));
    }
}
