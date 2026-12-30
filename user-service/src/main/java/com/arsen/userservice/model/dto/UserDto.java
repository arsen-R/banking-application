package com.arsen.userservice.model.dto;

import com.arsenr.model.enums.ResidencyStatus;
import com.arsen.userservice.model.enums.UserStatus;
import com.arsenr.model.enums.CountryCode;

import java.util.Date;

public record UserDto(
        String id,
        String authId,
        String firstName,
        String middleName,
        String lastName,
        String email,
        Date birthday,
        String cellPhoneNumber,
        UserStatus userStatus,
        AddressDto address,
        CountryCode citizenship,
        ResidencyStatus residencyStatus
) {
    public UserDto(String authId,
                   String firstName,
                   String middleName,
                   String lastName,
                   String email,
                   Date birthday,
                   String cellPhoneNumber,
                   UserStatus userStatus,
                   AddressDto address,
                   CountryCode citizenship,
                   ResidencyStatus residencyStatus) {
        this(null, authId, firstName, middleName, lastName, email, birthday, cellPhoneNumber, userStatus, address, citizenship, residencyStatus);
    }

    public UserDto(String authId,
                   String firstName,
                   String lastName,
                   String email,
                   Date birthday,
                   String cellPhoneNumber,
                   UserStatus userStatus,
                   AddressDto address,
                   CountryCode citizenship,
                   ResidencyStatus residencyStatus) {
        this(null, authId, firstName, "", lastName, email, birthday, cellPhoneNumber, userStatus, address, citizenship, residencyStatus);
    }
}
