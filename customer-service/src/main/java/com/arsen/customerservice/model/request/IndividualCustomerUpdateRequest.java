package com.arsen.customerservice.model.request;

import com.arsenr.component.annotation.CellPhoneNumber;
import com.arsenr.model.enums.CountryCode;
import com.arsenr.model.enums.ResidencyStatus;
import com.arsenr.model.request.AddressRequest;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.util.Date;

public record IndividualCustomerUpdateRequest(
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
        String cellPhoneNumber,
        @Valid
        @NotNull(message = "The address is required")
        AddressRequest address,
        @NotNull(message = "The citizenship is required")
        CountryCode citizenship,
        @NotNull(message = "The residency status is required")
        ResidencyStatus residencyStatus
) {
}
