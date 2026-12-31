package com.arsen.customerservice.model.dto;

import com.arsenr.model.enums.CountryCode;
import com.arsenr.model.enums.HomeType;
import com.arsenr.model.enums.StateCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddressDto(
        @NotBlank(message = "The street name is required")
        String streetName,
        String apartmentUnit,
        @NotBlank(message = "The city is required")
        String city,
        @NotBlank(message = "The county is required")
        String county,
        @NotBlank(message = "The zipcode is required")
        String zipcode,
        @NotNull(message = "The state is required")
        StateCode stateCode,
        @NotNull(message = "The country is required")
        CountryCode countryCode,
        @NotNull(message = "The home type is required")
        HomeType homeType
) {
        public AddressDto(String streetName, String city, String county, String zipcode, StateCode stateCode, CountryCode countryCode, HomeType homeType) {
                this(streetName, "", city, county, zipcode, stateCode, countryCode, homeType);
        }
}
