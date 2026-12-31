package com.arsen.customerservice.model.entity;

import com.arsenr.model.enums.CountryCode;
import com.arsenr.model.enums.HomeType;
import com.arsenr.model.enums.StateCode;
import com.arsenr.model.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Address extends BaseEntity {
    @Column(name = "street_name", nullable = false)
    private String streetName;
    @Column(name = "apartment_unit", nullable = true)
    private String apartmentUnit;
    @Column(name = "city", nullable = false)
    private String city;
    @Column(name = "county", nullable = true)
    private String county;
    @Column(name = "zipcode", nullable = false)
    private String zipcode;
    @Enumerated(EnumType.STRING)
    @Column(name = "state_code", nullable = false)
    private StateCode stateCode;
    @Enumerated(EnumType.STRING)
    @Column(name = "country_code", nullable = false)
    private CountryCode countryCode;
    @Enumerated(EnumType.STRING)
    @Column(name = "home_type", nullable = false)
    private HomeType homeType;
    @OneToOne(mappedBy = "address")
    private IndividualCustomer customer;

    public Address(String streetName,
                   String apartmentUnit,
                   String city,
                   String county,
                   String zipcode,
                   StateCode stateCode,
                   CountryCode countryCode,
                   HomeType homeType) {
        this.streetName = streetName;
        this.apartmentUnit = apartmentUnit;
        this.city = city;
        this.county = county;
        this.zipcode = zipcode;
        this.stateCode = stateCode;
        this.countryCode = countryCode;
        this.homeType = homeType;
    }

    public Address(String streetName,
                   String city,
                   String county,
                   String zipcode,
                   StateCode stateCode,
                   CountryCode countryCode,
                   HomeType homeType) {
        this.streetName = streetName;
        this.city = city;
        this.county = county;
        this.zipcode = zipcode;
        this.stateCode = stateCode;
        this.countryCode = countryCode;
        this.homeType = homeType;
    }
}
