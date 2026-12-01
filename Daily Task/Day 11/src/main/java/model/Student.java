
package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Student {

    private int id;
    private String name;
    private String email;
    private List<String> subjects;

    public Student(int id, String name, String email,
                   List<String> subjects) {
        this.id = id;

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name;

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        this.email = email;

        if (subjects == null) {
            throw new IllegalArgumentException("Subjects cannot be null");
        }
        this.subjects = new ArrayList<>(subjects);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        this.email = email;
    }

    public List<String> getSubjects() {
        return new ArrayList<>(subjects);
    }

    public void setSubjects(List<String> subjects) {
        if (subjects == null) {
            throw new IllegalArgumentException("Subjects cannot be null");
        }
        this.subjects = new ArrayList<>(subjects);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Student)) {
            return false;
        }

        Student other = (Student) obj;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Student{id=" + id
                + ", name='" + name
                + "', email='" + email
                + "', subjects=" + subjects + "}";
    }
}
