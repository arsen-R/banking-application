package com.arsen.customerservice.repository;

import com.arsen.customerservice.model.entity.Address;
import com.arsen.customerservice.model.entity.IndividualCustomer;
import com.arsen.customerservice.model.enums.CustomerStatus;
import com.arsen.customerservice.util.DateUtil;
import com.arsenr.model.enums.CountryCode;
import com.arsenr.model.enums.HomeType;
import com.arsenr.model.enums.ResidencyStatus;
import com.arsenr.model.enums.StateCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase
class IndividualCustomerRepositoryTest {
    @Autowired
    private IndividualCustomerRepository individualCustomerRepository;

    @Test
    void testFindUserByEmailShouldReturnUserWhenFoundByEmail() {
        String authId = UUID.randomUUID().toString();
        IndividualCustomer individualCustomer = individualCustomerRepository.save(new IndividualCustomer(authId, "Maria", "Rodriguez",
                "maria.rodriguez@example.test", DateUtil.asDate(LocalDate.of(1991, 8, 29)),
                "+18135550102",
                CustomerStatus.ACTIVE,
                new Address("4102 Pine St", "Tampa", "Hillsborough County", "33602", StateCode.FL, CountryCode.US, HomeType.MAILING),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        ));
        Optional<IndividualCustomer> savedUser = individualCustomerRepository.findByEmail("maria.rodriguez@example.test");

        assertTrue(savedUser.isPresent());
        assertEquals(individualCustomer.getId(), savedUser.get().getId());
        assertEquals(individualCustomer.getFirstName(), savedUser.get().getFirstName());
        assertEquals(individualCustomer.getLastName(), savedUser.get().getLastName());
        assertEquals(individualCustomer.getBirthday(), savedUser.get().getBirthday());
        assertEquals(individualCustomer.getCellPhoneNumber(), savedUser.get().getCellPhoneNumber());
    }

    @Test
    void testFindUserByEmailShouldReturnEmptyWhenEmailNotFound() {
        String authId = UUID.randomUUID().toString();
        individualCustomerRepository.save(new IndividualCustomer(authId, "Sofia", "Rossi", "sofia.rossi@example.test",
                DateUtil.asDate(LocalDate.of(2003, 12, 31)), "+16195550110",
                CustomerStatus.ACTIVE,
                new Address("1443 Cedar Ave", "San Diego", "San Diego County", "92101", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        ));
        Optional<IndividualCustomer> savedUser = individualCustomerRepository.findByEmail("mario.rodriguez@example.com");

        assertTrue(savedUser.isEmpty());
    }


    @Test
    void testFindUserByAuthIdShouldReturnUserWhenAuthIdFound() {
        String authId = UUID.randomUUID().toString();

        IndividualCustomer individualCustomer = new IndividualCustomer(authId, "Morgan", "Vera", "morgan.vera1993@example.com",
                DateUtil.asDate(LocalDate.of(1999, 6, 2)), "+1704550124",
                CustomerStatus.ACTIVE,
                new Address("7591 Pine St,", "Spokane", "Spokane County", "99201", StateCode.WA, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT
        );
        individualCustomerRepository.save(individualCustomer);
        Optional<IndividualCustomer> savedUser = individualCustomerRepository.findByAuthId(authId);

        assertTrue(savedUser.isPresent());
        assertEquals(individualCustomer.getId(), savedUser.get().getId());
        assertEquals(individualCustomer.getFirstName(), savedUser.get().getFirstName());
        assertEquals(individualCustomer.getLastName(), savedUser.get().getLastName());
        assertEquals(individualCustomer.getBirthday(), savedUser.get().getBirthday());
        assertEquals(individualCustomer.getCellPhoneNumber(), savedUser.get().getCellPhoneNumber());
    }

    @Test
    void testFindUserByAuthIdShouldReturnNullWhenAuthIdNotFound() {
        String authId = UUID.randomUUID().toString();
        String fakeAuthId = UUID.randomUUID().toString();
        individualCustomerRepository.save(new IndividualCustomer(authId, "Samuel", "Adeyemi", "david.kim@example.com",
                DateUtil.asDate(LocalDate.of(1979, 3, 10)), "+16195550124",
                CustomerStatus.ACTIVE,
                new Address("1797 Maple St", "Atlanta", "Fulton County", "30301", StateCode.GA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        ));
        Optional<IndividualCustomer> savedUser = individualCustomerRepository.findByAuthId(fakeAuthId);

        assertTrue(savedUser.isEmpty());
    }


    @Test
    void testExistsUserByAuthIdShouldReturnTrueWhenAuthIdExists() {
        String authId = UUID.randomUUID().toString();
        individualCustomerRepository.save(new IndividualCustomer(authId, "Noah", "Williams", "noah.williams@example.test",
                DateUtil.asDate(LocalDate.of(1965, 5, 21)), "+13125550116",
                CustomerStatus.ACTIVE,
                new Address("4562 Park Blvd", "Chicago", "Cook County", "60601", StateCode.IL, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        ));
        boolean isUserExistsByAuthId = individualCustomerRepository.existsByAuthId(authId);

        assertTrue(isUserExistsByAuthId);
    }

    @Test
    void testExistsUserByAuthIdShouldReturnFalseWhenAuthIdNotExists() {
        String authId = UUID.randomUUID().toString();
        String anotherAuthId = UUID.randomUUID().toString();
        individualCustomerRepository.save(new IndividualCustomer(authId, "Yuki", "Tanaka", "yuki.tanaka@example.test",
                DateUtil.asDate(LocalDate.of(1992, 9, 21)), "+13125550114",
                CustomerStatus.ACTIVE,
                new Address("4425 Lincoln St", "Worcester", "Worcester County", "01608", StateCode.MA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        ));
        boolean isUserExistsByAuthId = individualCustomerRepository.existsByAuthId(anotherAuthId);

        assertFalse(isUserExistsByAuthId);
    }

    @Test
    void testExistsUserByEmailShouldReturnTrueWhenEmailExists() {
        String authId = UUID.randomUUID().toString();
        individualCustomerRepository.save(new IndividualCustomer(authId, "Noah", "Williams", "noah.williams@example.test",
                DateUtil.asDate(LocalDate.of(1955, 1, 11)), "+17065550116",
                CustomerStatus.ACTIVE,
                new Address("1332 Maple St", "Athens", "Clarke County", "30601", StateCode.GA, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.TEMPORARY_RESIDENT
        ));
        boolean isUserExistsByAuthId = individualCustomerRepository.existsByEmail("noah.williams@example.test");

        assertTrue(isUserExistsByAuthId);
    }

    @Test
    void testExistsUserByEmailShouldReturnFalseWhenEmailNotExists() {
        String authId = UUID.randomUUID().toString();
        individualCustomerRepository.save(new IndividualCustomer(authId, "Lucia", "Cabello", "lucia.cabello@example.test",
                DateUtil.asDate(LocalDate.of(1993, 2, 21)), "+19725550114",
                CustomerStatus.ACTIVE,
                new Address("5542 Cedar Ave", "Dallas", "Dallas County", "75201", StateCode.TX, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.PERMANENT_RESIDENT
        ));
        boolean isUserExistsByAuthId = individualCustomerRepository.existsByEmail("brett.hunt@example.test");

        assertFalse(isUserExistsByAuthId);
    }
}