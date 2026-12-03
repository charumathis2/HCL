
import java.util.*;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Consumer;

public class StudentProcessor {

    public static void main(String[] args) {

        // Store at least 10 students
        List<Student> students = new ArrayList<>();

        students.add(new Student(101, "Arun", 85));
        students.add(new Student(102, "Priya", 45));
        students.add(new Student(103, "Karthik", 72));
        students.add(new Student(104, "Meena", 38));
        students.add(new Student(105, "Rahul", 90));
        students.add(new Student(106, "Divya", 55));
        students.add(new Student(107, "Vijay", 40));
        students.add(new Student(108, "Anu", 67));
        students.add(new Student(109, "Sanjay", 30));
        students.add(new Student(110, "Nila", 78));

        // Predicate: Filter students scoring 50 or above
        Predicate<Student> passed =
                student -> student.getMarks() >= 50;

        // Function: Convert Student into display string
        Function<Student, String> display =
                student -> "ID: " + student.getStudentId()
                        + ", Name: " + student.getName()
                        + ", Marks: " + student.getMarks();

        // Consumer: Print the display string
        Consumer<String> printer =
                result -> System.out.println(result);

        System.out.println("Students scoring 50 or above:");

        students.stream()
                .filter(passed)
                .map(display)
                .forEach(printer);
    }
}
