
package repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import model.Student;

public class StudentRepository {

    private final Map<Integer, Student> students =
            new LinkedHashMap<>();

    public void save(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        students.put(student.getId(), student);
    }

    public Optional<Student> findById(int id) {
        return Optional.ofNullable(students.get(id));
    }

    public List<Student> findAll() {
        return new ArrayList<>(students.values());
    }

    public boolean deleteById(int id) {
        return students.remove(id) != null;
    }
}
