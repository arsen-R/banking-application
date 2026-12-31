package com.arsen.customerservice.model.dto;

import com.arsenr.model.enums.ResidencyStatus;
import com.arsen.customerservice.model.enums.CustomerStatus;
import com.arsenr.model.enums.CountryCode;

import java.util.Date;

public record IndividualCustomerDto(
        String id,
        String authId,
        String firstName,
        String middleName,
        String lastName,
        String email,
        Date birthday,
        String cellPhoneNumber,
        CustomerStatus customerStatus,
        AddressDto address,
        CountryCode citizenship,
        ResidencyStatus residencyStatus
) {
    public IndividualCustomerDto(String authId,
                                 String firstName,
                                 String middleName,
                                 String lastName,
                                 String email,
                                 Date birthday,
                                 String cellPhoneNumber,
                                 CustomerStatus customerStatus,
                                 AddressDto address,
                                 CountryCode citizenship,
                                 ResidencyStatus residencyStatus) {
        this(null, authId, firstName, middleName, lastName, email, birthday, cellPhoneNumber, customerStatus, address, citizenship, residencyStatus);
    }

    public IndividualCustomerDto(String authId,
                                 String firstName,
                                 String lastName,
                                 String email,
                                 Date birthday,
                                 String cellPhoneNumber,
                                 CustomerStatus customerStatus,
                                 AddressDto address,
                                 CountryCode citizenship,
                                 ResidencyStatus residencyStatus) {
        this(null, authId, firstName, "", lastName, email, birthday, cellPhoneNumber, customerStatus, address, citizenship, residencyStatus);
    }
}
