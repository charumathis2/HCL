
package app;

import java.util.Arrays;

import model.Student;
import model.Course;
import repository.StudentRepository;
import repository.CourseRepository;
import service.StudentService;

public class Main {
    public static void main(String[] args) {

        StudentRepository studentRepository = new StudentRepository();
        StudentService studentService = new StudentService(studentRepository);

        Student student1 = new Student(
                101, "Arun", "arun@gmail.com",
                Arrays.asList("Java", "SQL")
        );

        Student student2 = new Student(
                102, "Priya", "priya@gmail.com",
                Arrays.asList("Python", "AI")
        );

        studentService.addStudent(student1);
        studentService.addStudent(student2);

        System.out.println("--- All Students ---");
        studentService.getAllStudents().forEach(System.out::println);

        System.out.println("\n--- Search Student 101 ---");
        studentService.getStudent(101).ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Student not found")
        );

        CourseRepository courseRepository = new CourseRepository();
        courseRepository.save(new Course(1, "Java Full Stack", 6));

        System.out.println("\n--- All Courses ---");
        courseRepository.findAll().forEach(System.out::println);

        System.out.println("\nDelete student 102: "
                + studentService.deleteStudent(102));

        System.out.println("\n--- Students After Delete ---");
        studentService.getAllStudents().forEach(System.out::println);
    }
}
