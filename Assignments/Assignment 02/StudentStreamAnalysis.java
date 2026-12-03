
import java.util.ArrayList;
import java.util.List;
import java.util.DoubleSummaryStatistics;

public class StudentStreamAnalysis {

    public static void main(String[] args) {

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

        // Count students who passed
        long passedCount = students.stream()
                .filter(student -> student.getMarks() >= 50)
                .count();

        // Calculate highest and average marks
        DoubleSummaryStatistics statistics = students.stream()
                .mapToDouble(Student::getMarks)
                .summaryStatistics();

        System.out.println("Student Performance Report");
        System.out.println("--------------------------");
        System.out.println("Total Students: " + students.size());
        System.out.println("Passed Students: " + passedCount);
        System.out.println("Highest Mark: " + statistics.getMax());
        System.out.println("Average Mark: " + statistics.getAverage());
    }
}
