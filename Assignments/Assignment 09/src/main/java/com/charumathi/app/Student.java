
package com.charumathi.app;

public class Student {

    private Long id;
    private String name;
    private int marks;
    private String grade;

    public Student() {}

    public Student(Long id, String name, int marks, String grade) {
        this.id = id;
        this.name = name;
        this.marks = marks;
        this.grade = grade;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getMarks() { return marks; }
    public String getGrade() { return grade; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setMarks(int marks) { this.marks = marks; }
    public void setGrade(String grade) { this.grade = grade; }
}
