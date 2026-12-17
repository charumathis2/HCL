
package com.farmersmarket.authservice.dto;

public class UserProfileResponse {

    private Long id;
    private String fullName;
    private String email;
    private String role;
    private String phone;

    public UserProfileResponse(Long id, String fullName,
                               String email, String role, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.phone = phone;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
}
