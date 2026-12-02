

package repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import model.Course;

public class CourseRepository {

    private final Map<Integer, Course> courses = new HashMap<>();

    public void save(Course course) {
        Objects.requireNonNull(course, "Course cannot be null");

        Course copy = new Course(
                course.getId(),
                course.getCourseName(),
                course.getDurationInMonths()
        );

        courses.put(copy.getId(), copy);
    }

    public Optional<Course> findById(int id) {
        Course course = courses.get(id);

        if (course == null) {
            return Optional.empty();
        }

        return Optional.of(new Course(
                course.getId(),
                course.getCourseName(),
                course.getDurationInMonths()
        ));
    }

    public List<Course> findAll() {
        List<Course> result = new ArrayList<>();

        for (Course course : courses.values()) {
            result.add(new Course(
                    course.getId(),
                    course.getCourseName(),
                    course.getDurationInMonths()
            ));
        }

        return result;
    }

    public boolean deleteById(int id) {
        return courses.remove(id) != null;
    }
}
