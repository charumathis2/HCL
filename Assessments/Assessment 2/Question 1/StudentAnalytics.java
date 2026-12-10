
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class StudentAnalytics {

    public static void main(String[] args) {

        // Create 10 student records
        List<Student> students = List.of(
            new Student(101, "Arun", "CSE", 6, 85, 90, 88),
            new Student(102, "Priya", "IT", 6, 92, 87, 95),
            new Student(103, "Rahul", "CSE", 6, 65, 70, 72),
            new Student(104, "Divya", "ECE", 6, 78, 82, 80),
            new Student(105, "Karthik", "IT", 6, 88, 91, 84),
            new Student(106, "Sneha", "CSE", 6, 95, 96, 98),
            new Student(107, "Vijay", "MECH", 6, 60, 68, 65),
            new Student(108, "Ananya", "ECE", 6, 89, 85, 90),
            new Student(109, "Ajay", "CSE", 6, 75, 80, 78),
            new Student(110, "Meena", "IT", 6, 91, 93, 89)
        );

        // Display all students
        System.out.println("===== ALL STUDENT RECORDS =====");
        students.forEach(System.out::println);

        // Filter students scoring above 75%
        System.out.println("\n===== STUDENTS ABOVE 75% =====");

        Predicate<Student> highScorer =
                student -> student.getPercentage() > 75;

        List<Student> topStudents = students.stream()
                .filter(highScorer)
                .collect(Collectors.toList());

        topStudents.forEach(System.out::println);

        // Calculate overall average marks
        System.out.println("\n===== OVERALL AVERAGE MARKS =====");

        double averageMarks = students.stream()
                .mapToDouble(Student::getPercentage)
                .average()
                .orElse(0.0);

        System.out.printf("Overall Average: %.2f%%%n", averageMarks);

        // Find class topper
        System.out.println("\n===== CLASS TOPPER =====");

        Student topper = students.stream()
                .max(Comparator.comparingDouble(Student::getTotalMarks))
                .orElse(null);

        if (topper != null) {
            System.out.println(topper);
        }

        // Group students by department
        System.out.println("\n===== DEPARTMENT-WISE STUDENTS =====");

        Map<String, List<Student>> departmentGroups = students.stream()
                .collect(Collectors.groupingBy(Student::getDepartment));

        departmentGroups.forEach((department, studentList) -> {
            System.out.println("\nDepartment: " + department);
            studentList.forEach(System.out::println);
        });

        // Sort students by total marks
        System.out.println("\n===== STUDENTS RANKED BY TOTAL MARKS =====");

        List<Student> sortedStudents = students.stream()
                .sorted(Comparator.comparingDouble(Student::getTotalMarks)
                        .reversed())
                .toList();

        sortedStudents.forEach(System.out::println);

        // Search student using Optional
        System.out.println("\n===== SEARCH STUDENT =====");

        int searchId = 105;

        Optional<Student> foundStudent = students.stream()
                .filter(student -> student.getStudentId() == searchId)
                .findFirst();

        System.out.println(foundStudent.map(Student::getStudentName)
                .orElse("Student not found"));

        // Department-wise performance report
        System.out.println("\n===== DEPARTMENT PERFORMANCE =====");

        departmentGroups.forEach((dept, list) -> {
            double avg = list.stream()
                    .mapToDouble(Student::getPercentage)
                    .average()
                    .orElse(0.0);

            System.out.printf("%s | Students: %d | Average: %.2f%%%n",
                    dept, list.size(), avg);
        });

        // Asynchronous performance report
        System.out.println("\n===== ASYNC REPORT =====");

        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
            System.out.println("Generating report...");

            students.forEach(s ->
                    System.out.println(s.getStudentName() + " - "
                            + s.getPercentage() + "%")
            );
        });

        future.join();

        System.out.println("Report completed!");
    }
}
