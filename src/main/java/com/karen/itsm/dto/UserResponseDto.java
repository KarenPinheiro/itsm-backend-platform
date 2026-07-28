package com.karen.itsm.dto;
import com.karen.itsm.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// Deliberately has NO password field. This is what fixes the leak
// where raw entities were being returned straight from controllers.
@Getter
@Setter
@AllArgsConstructor
public class UserResponseDto {

    private Long id;
    private String username;
    private String email;
    private Role role;
}

