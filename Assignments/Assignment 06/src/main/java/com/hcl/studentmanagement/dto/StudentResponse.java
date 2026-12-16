
package com.hcl.studentmanagement.dto;

public record StudentResponse(
    Long id,
    String name,
    String email,
    Integer age,
    String department
) {}

