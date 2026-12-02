
package model;

import java.util.Objects;

public class Course {

    private final int id;
    private String courseName;
    private int durationInMonths;

    public Course(int id, String courseName, int durationInMonths) {

        if (id <= 0) {
            throw new IllegalArgumentException("Course ID must be positive");
        }
        this.id = id;

        if (courseName == null || courseName.isBlank()) {
            throw new IllegalArgumentException("Course name cannot be empty");
        }
        this.courseName = courseName;

        if (durationInMonths <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        this.durationInMonths = durationInMonths;
    }

    public int getId() {
        return id;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        if (courseName == null || courseName.isBlank()) {
            throw new IllegalArgumentException("Course name cannot be empty");
        }
        this.courseName = courseName;
    }

    public int getDurationInMonths() {
        return durationInMonths;
    }

    public void setDurationInMonths(int durationInMonths) {
        if (durationInMonths <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        this.durationInMonths = durationInMonths;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Course other)) {
            return false;
        }

        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Course{id=" + id
                + ", courseName='" + courseName + '\''
                + ", durationInMonths=" + durationInMonths
                + '}';
    }
}
