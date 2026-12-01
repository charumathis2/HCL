package repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import model.Course;

public class CourseRepository {

    private final Map<Integer, Course> courses =
            new LinkedHashMap<>();

    public void save(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        courses.put(course.getId(), course);
    }

    public Optional<Course> findById(int id) {
        return Optional.ofNullable(courses.get(id));
    }

    public List<Course> findAll() {
        return new ArrayList<>(courses.values());
    }

    public boolean deleteById(int id) {
        return courses.remove(id) != null;
    }
}
