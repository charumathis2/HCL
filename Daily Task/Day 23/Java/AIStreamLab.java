
import java.util.*;
import java.util.stream.Collectors;

class Student {
    private String name;
    private String department;
    private int marks;

    public Student(String name, String department, int marks) {
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public int getMarks() {
        return marks;
    }

    @Override
    public String toString() {
        return name + " - " + department + " - " + marks;
    }
}

public class AIStreamLab {
    public static void main(String[] args) {

        List<Student> students = List.of(
            new Student("Arun", "CSE", 85),
            new Student("Bala", "IT", 70),
            new Student("Charan", "CSE", 92),
            new Student("Divya", "IT", 88),
            new Student("Esha", "ECE", 65)
        );

        // Pipeline 1: Find students scoring above 80
        List<Student> highScorers = students.stream()
            .filter(s -> s.getMarks() > 80)
            .collect(Collectors.toList());

        System.out.println("1. Students scoring above 80:");
        highScorers.forEach(System.out::println);

        // Pipeline 2: Count students in each department
        Map<String, Long> departmentCount = students.stream()
            .collect(Collectors.groupingBy(
                Student::getDepartment,
                Collectors.counting()
            ));

        System.out.println("\n2. Student count by department:");
        System.out.println(departmentCount);

        // Pipeline 3: Average marks by department
        Map<String, Double> averageMarks = students.stream()
            .collect(Collectors.groupingBy(
                Student::getDepartment,
                Collectors.averagingInt(Student::getMarks)
            ));

        System.out.println("\n3. Average marks by department:");
        System.out.println(averageMarks);
    }
}
