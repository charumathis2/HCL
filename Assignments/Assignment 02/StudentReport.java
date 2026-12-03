
public class StudentReport {

    // Switch expression to calculate grade
    public static String calculateGrade(double marks) {
        int score = (int) marks / 10;

        return switch (score) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }

    public static void main(String[] args) {

        int studentId = 103;
        String name = "Karthik";
        double marks = 72;

        String grade = calculateGrade(marks);

        // Text block for formatted report
        String report = """
                =================================
                       STUDENT REPORT
                =================================
                Student ID : %d
                Name       : %s
                Marks      : %.2f
                Grade      : %s
                =================================
                """.formatted(studentId, name, marks, grade);

        System.out.println(report);
    }
}
