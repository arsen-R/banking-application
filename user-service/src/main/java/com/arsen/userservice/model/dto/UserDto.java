package com.arsen.userservice.model.dto;

import com.arsen.userservice.model.enums.UserStatus;
import jakarta.validation.constraints.Email;
import lombok.Builder;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public record UserDto(
        String id,
        String authId,
        String firstName,
        String middleName,
        String lastName,
        String email,
        Date birthday,
        String cellPhoneNumber,
        Set<RoleDto> roles
) {
    public UserDto(String authId,
                   String firstName,
                   String middleName,
                   String lastName,
                   String email,
                   Date birthday,
                   String cellPhoneNumber) {
        this(null, authId, firstName, middleName, lastName, email, birthday, cellPhoneNumber, Set.of());
    }

    public UserDto(String authId,
                   String firstName,
                   String lastName,
                   String email,
                   Date birthday,
                   String cellPhoneNumber) {
        this(null, authId, firstName, "", lastName, email, birthday, cellPhoneNumber, Set.of());
    }

    public UserDto(String authId,
                   String firstName,
                   String middleName,
                   String lastName,
                   String email,
                   Date birthday,
                   String cellPhoneNumber,
                   Set<RoleDto> roles) {
        this(null, authId, firstName, middleName, lastName, email, birthday, cellPhoneNumber, roles);
    }

    public UserDto(String authId,
                   String firstName,
                   String lastName,
                   String email,
                   Date birthday,
                   String cellPhoneNumber,
                   Set<RoleDto> roles) {
        this(null, authId, firstName, "", lastName, email, birthday, cellPhoneNumber, roles);
    }
}
