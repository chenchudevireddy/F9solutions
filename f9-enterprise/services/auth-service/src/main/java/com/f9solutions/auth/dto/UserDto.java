package com.f9solutions.auth.dto;

import com.f9solutions.auth.model.User.Provider;
import com.f9solutions.auth.model.User.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private Provider provider;
    private String avatarUrl;
    private boolean emailVerified;
}
