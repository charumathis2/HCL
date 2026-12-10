
public class Student {

    private int studentId;
    private String studentName;
    private String department;
    private int semester;

    private double subject1Marks;
    private double subject2Marks;
    private double subject3Marks;

    // Constructor
    public Student(int studentId, String studentName,
                   String department, int semester,
                   double subject1Marks,
                   double subject2Marks,
                   double subject3Marks) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.semester = semester;
        this.subject1Marks = subject1Marks;
        this.subject2Marks = subject2Marks;
        this.subject3Marks = subject3Marks;
    }

    // Getters
    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    // Calculate total marks
    public double getTotalMarks() {
        return subject1Marks + subject2Marks + subject3Marks;
    }

    // Calculate average percentage
    public double getPercentage() {
        return getTotalMarks() / 3.0;
    }

    // Display student details
    
    @Override
    public String toString() {
        return "ID: " + studentId +
                " | Name: " + studentName +
                " | Department: " + department +
                " | Semester: " + semester +
                " | Subject 1: " + subject1Marks +
                " | Subject 2: " + subject2Marks +
                " | Subject 3: " + subject3Marks +
                " | Total: " + getTotalMarks() +
                " | Percentage: " + String.format("%.2f", getPercentage()) + "%";
    }
}
