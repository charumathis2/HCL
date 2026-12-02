
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class Student {
    private int id;
    private String name;
    private String email;
    private List<String> subjects;

    public Student(int id, String name, String email, List<String> subjects) {
        this.id = id;
        this.name = validateText(name, "name");
        this.email = validateText(email, "email");
        this.subjects = copyAndValidateSubjects(subjects);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateText(name, "name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validateText(email, "email");
    }

    public List<String> getSubjects() {
        return new ArrayList<>(subjects);
    }

    public void setSubjects(List<String> subjects) {
        this.subjects = copyAndValidateSubjects(subjects);
    }

    private static String validateText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        return value;
    }

    private static List<String> copyAndValidateSubjects(List<String> subjects) {
        Objects.requireNonNull(subjects, "subjects must not be null");
        List<String> copy = new ArrayList<>(subjects.size());
        for (String subject : subjects) {
            copy.add(validateText(subject, "subject"));
        }
        return copy;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Student other)) {
            return false;
        }
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', email='" + email
                + "', subjects=" + subjects + '}';
    }
}

