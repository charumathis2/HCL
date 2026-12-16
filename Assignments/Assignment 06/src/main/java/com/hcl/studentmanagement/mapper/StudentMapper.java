
package com.hcl.studentmanagement.mapper;

import com.hcl.studentmanagement.dto.StudentRequest;
import com.hcl.studentmanagement.dto.StudentResponse;
import com.hcl.studentmanagement.entity.Student;

public class StudentMapper {

    public static Student toEntity(StudentRequest request) {

        return new Student(
            request.name(),
            request.email(),
            request.age(),
            request.department()
        );
    }

    public static StudentResponse toResponse(Student student) {

        return new StudentResponse(
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getAge(),
            student.getDepartment()
        );
    }
}
