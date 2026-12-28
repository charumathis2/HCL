
package com.charumathi.app;

import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryStudentRepository implements StudentRepository {

    private final ConcurrentHashMap<Long, Student> students =
            new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Student save(Student student) {

        if (student.getId() == null) {
            student.setId(idGenerator.getAndIncrement());
        }

        students.put(student.getId(), student);

        return student;
    }

    @Override
    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(students.get(id));
    }
}
