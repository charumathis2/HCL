
package com.charumathi.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private static final Logger logger =
            LoggerFactory.getLogger(StudentService.class);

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
            logger.warn("Student creation failed: name is missing");
            throw new IllegalArgumentException("Student name is required");
        }

        try {
            student.setGrade(
                    gradeCalculator.calculateGrade(student.getMarks())
            );

            Student savedStudent = studentRepository.save(student);

            logger.info("Student created successfully. ID: {}",
                    savedStudent.getId());

            return savedStudent;

        } catch (RuntimeException exception) {
            logger.error("Unexpected failure while creating student",
                    exception);
            throw exception;
        }
    }

    public Student getStudent(Long id) {

        return studentRepository.findById(id)
                .map(student -> {
                    logger.info("Student retrieved successfully. ID: {}", id);
                    return student;
                })
                .orElseThrow(() -> {
                    logger.warn("Student not found. ID: {}", id);
                    return new IllegalArgumentException("Student not found");
                });
    }
}
