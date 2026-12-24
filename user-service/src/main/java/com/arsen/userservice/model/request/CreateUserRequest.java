package com.arsen.userservice.model.request;

import com.arsen.userservice.model.dto.RoleDto;
import com.arsenr.component.annotation.CellPhoneNumber;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.util.Date;
import java.util.Set;

public record CreateUserRequest(
        String authId,
        @NotBlank(message = "The first name is required")
        String firstName,
        String middleName,
        @NotBlank(message = "The last name is required")
        String lastName,
        @Email
        @NotBlank(message = "Please enter email")
        String email,
        @NotNull(message = "The birthday is required")
        @Past(message = "The birthday must be in the past")
        @JsonFormat(pattern = "dd/MM/yyyy")
        Date birthday,
        @NotBlank(message = "The cell phone number is required")
        @CellPhoneNumber
        String cellPhoneNumber
) {
    public CreateUserRequest(String firstName, String lastName, String email, Date birthday, String cellPhoneNumber) {
        this("", firstName, "", lastName, email, birthday, cellPhoneNumber);
    }
}
