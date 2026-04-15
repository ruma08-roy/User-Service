package com.ums.user.dto;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data //from Lombok- it creates all getters, setters,
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String name;
    private String email;

    /**public UserResponse(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }**/
}