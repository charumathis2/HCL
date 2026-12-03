
import java.util.List;
import java.util.Optional;

public class StudentSearch {

    public static Optional<Student> findStudentById(
            List<Student> students, int id) {

        return students.stream()
                .filter(student -> student.getStudentId() == id)
                .findFirst();
    }

    public static void main(String[] args) {

        List<Student> students = List.of(
                new Student(101, "Arun", 85),
                new Student(102, "Priya", 45),
                new Student(103, "Karthik", 72),
                new Student(104, "Meena", 38),
                new Student(105, "Rahul", 90),
                new Student(106, "Divya", 55),
                new Student(107, "Vijay", 40),
                new Student(108, "Anu", 67),
                new Student(109, "Sanjay", 30),
                new Student(110, "Nila", 78)
        );

        // Search for an existing student
        Optional<Student> result = findStudentById(students, 103);

        result.ifPresentOrElse(
                student -> System.out.println(
                        "Student Found: " + student.getName()
                                + ", Marks: " + student.getMarks()),
                () -> System.out.println("Student not found")
        );

        // Search for a non-existing student
        Optional<Student> missing = findStudentById(students, 999);

        System.out.println("Search for ID 999:");

        System.out.println(
                missing.map(Student::getName)
                        .orElse("Student not found")
        );
    }
}
