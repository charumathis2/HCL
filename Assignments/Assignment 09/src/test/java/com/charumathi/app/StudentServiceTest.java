
package com.charumathi.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(
                studentRepository, new GradeCalculator());
    }

    @Test
    void shouldAddStudentAndCalculateGrade() {
        Student student = new Student(null, "Arun", 85, null);

        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = studentService.addStudent(student);

        assertEquals("A", result.getGrade());
        assertEquals("Arun", result.getName());
        verify(studentRepository, times(1)).save(student);
    }

    @Test
    void shouldGetStudentById() {
        Student student = new Student(1L, "Arun", 85, "A");

        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(student));

        Student result = studentService.getStudent(1L);

        assertEquals("Arun", result.getName());
        verify(studentRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenStudentNotFound() {
        when(studentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> studentService.getStudent(99L));

        verify(studentRepository).findById(99L);
    }

    @Test
    void shouldRejectBlankStudentName() {
        Student student = new Student(null, " ", 80, null);

        assertThrows(IllegalArgumentException.class,
                () -> studentService.addStudent(student));

        verify(studentRepository, never()).save(any());
    }
}
