package com.arsen.customerservice.model.entity;

import com.arsenr.model.enums.ResidencyStatus;
import com.arsen.customerservice.model.enums.CustomerStatus;
import com.arsenr.model.entity.BaseEntity;
import com.arsenr.model.enums.CountryCode;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Table(name = "users")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class IndividualCustomer extends BaseEntity {
    @Column(unique = true, updatable = false)
    private String authId;
    @Column(nullable = false, name = "first_name")
    private String firstName;
    @Column(name = "middle_name")
    private String middleName;
    @Column(nullable = false, name = "last_name")
    private String lastName;
    @Column(nullable = false, name = "email")
    private String email;
    @Column(nullable = false, name = "birthday")
    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private Date birthday;
    @Column(nullable = false, name = "cell_phone_number")
    private String cellPhoneNumber;
    @Enumerated(EnumType.STRING)
    private CustomerStatus customerStatus;
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id", unique = false)
    private Address address;
    @Enumerated(EnumType.STRING)
    @Column(name = "citizenship", nullable = false)
    private CountryCode citizenship;
    @Enumerated(EnumType.STRING)
    @Column(name = "residency_status", nullable = false)
    private ResidencyStatus residencyStatus;

    public IndividualCustomer(String authId,
                              String firstName,
                              String lastName,
                              String email,
                              Date birthday,
                              String cellPhoneNumber,
                              CustomerStatus customerStatus,
                              Address address,
                              CountryCode citizenship,
                              ResidencyStatus residencyStatus) {
        this.authId = authId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.birthday = birthday;
        this.cellPhoneNumber = cellPhoneNumber;
        this.customerStatus = customerStatus;
        this.address = address;
        this.citizenship = citizenship;
        this.residencyStatus = residencyStatus;
    }

    public IndividualCustomer(String id,
                              String authId,
                              String firstName,
                              String middleName,
                              String lastName,
                              String email,
                              Date birthday,
                              String cellPhoneNumber,
                              CustomerStatus customerStatus,
                              Address address,
                              CountryCode citizenship,
                              ResidencyStatus residencyStatus) {
        this.setId(id);
        this.authId = authId;
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.email = email;
        this.birthday = birthday;
        this.cellPhoneNumber = cellPhoneNumber;
        this.customerStatus = customerStatus;
        this.address = address;
        this.citizenship = citizenship;
        this.residencyStatus = residencyStatus;
    }
}
