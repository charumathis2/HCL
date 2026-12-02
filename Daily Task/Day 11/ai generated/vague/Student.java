import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;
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

    

}
