
public class Student {

    private int studentId;
    private String name;
    private double marks;

    public Student(int studentId, String name, double marks) {
        this.studentId = studentId;
        this.name = name;
        this.marks = marks;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public double getMarks() {
        return marks;
    }

    public void displayStudent() {
        System.out.println("Student ID: " + studentId);
        System.out.println("Name: " + name);
        System.out.println("Marks: " + marks);
    }

    public void updateMarks(double marks) {
        this.marks = marks;
    }
    public static Student searchStudent(Student[] students, int id) {
    for (Student student : students) {
        if (student.getStudentId() == id) {
            return student;
        }
    }
    return null;
}
}
