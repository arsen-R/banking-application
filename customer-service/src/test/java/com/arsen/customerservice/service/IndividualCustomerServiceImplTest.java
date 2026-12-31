package com.arsen.customerservice.service;

import com.arsen.customerservice.exception.CreateCustomerException;
import com.arsen.customerservice.exception.CustomerNotFoundException;
import com.arsen.customerservice.model.dto.AddressDto;
import com.arsen.customerservice.model.dto.IndividualCustomerDto;
import com.arsen.customerservice.model.entity.Address;
import com.arsen.customerservice.model.entity.IndividualCustomer;
import com.arsen.customerservice.model.enums.CustomerStatus;
import com.arsen.customerservice.model.mapper.AddressMapper;
import com.arsen.customerservice.model.mapper.IndividualCustomerMapper;
import com.arsen.customerservice.model.request.ChangeCustomerStatusRequest;
import com.arsen.customerservice.model.request.CreateIndividualCustomerRequest;
import com.arsen.customerservice.model.request.IndividualCustomerUpdateRequest;
import com.arsen.customerservice.model.response.PageResponse;
import com.arsen.customerservice.repository.IndividualCustomerRepository;
import com.arsen.customerservice.util.DateUtil;
import com.arsenr.model.enums.CountryCode;
import com.arsenr.model.enums.HomeType;
import com.arsenr.model.enums.ResidencyStatus;
import com.arsenr.model.enums.StateCode;
import com.arsenr.model.request.AddressRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IndividualCustomerServiceImplTest {
    @InjectMocks
    private IndividualCustomerServiceImpl userService;
    @Mock
    private IndividualCustomerRepository individualCustomerRepository;
    @Mock
    private IndividualCustomerMapper individualCustomerMapper;
    @Mock
    private AddressMapper addressMapper;

    @Test
    void testFindAllUsersShouldReturnAllUsersWhenUsersAreFound() {
        int page = 0;
        int pageSize = 4;
        List<IndividualCustomer> individualCustomers = List.of(
                new IndividualCustomer(UUID.randomUUID().toString(), "Wei", "Chen", "weichen1989@example.test",
                        DateUtil.asDate(LocalDate.of(1989, 1, 12)), "+17502277201",
                        CustomerStatus.ACTIVE,
                        new Address("5828 Park Blvd", "Colorado Springs", "El Paso County", "80903", StateCode.CO, CountryCode.US, HomeType.HOME),
                        CountryCode.US,
                        ResidencyStatus.US_CITIZEN
                ),
                new IndividualCustomer(UUID.randomUUID().toString(), "Maria", "Rodriguez", "maria.rodriguez@example.test",
                        DateUtil.asDate(LocalDate.of(1987, 8, 12)), "+12149872654",
                        CustomerStatus.ACTIVE,
                        new Address("4630 Madison Ave", "Dallas", "Dallas County", "75201", StateCode.TX, CountryCode.US, HomeType.HOME),
                        CountryCode.CO,
                        ResidencyStatus.TEMPORARY_RESIDENT
                ),
                new IndividualCustomer(UUID.randomUUID().toString(), "Sofia", "Rossi", "sofia.rossi@example.test",
                        DateUtil.asDate(LocalDate.of(1996, 10, 26)), "+17922962139",
                        CustomerStatus.ACTIVE,
                        new Address("6648 Lincoln St", "Apt 9090", "Chicago", "Cook County", "60601", StateCode.IL, CountryCode.US, HomeType.MAILING),
                        CountryCode.UK,
                        ResidencyStatus.US_CITIZEN
                ),
                new IndividualCustomer(UUID.randomUUID().toString(), "Jack", "Jordan", "Griffin",
                        "jack.jordan.griffin@example.test", DateUtil.asDate(LocalDate.of(1967, 7, 30)),
                        "+13674796820", CustomerStatus.ACTIVE,
                        new Address("4273 Main St", "Seattle", "Dallas County", "98101", StateCode.WA, CountryCode.US, HomeType.PRINCIPAL_OFFICE),
                        CountryCode.US,
                        ResidencyStatus.US_CITIZEN
                )
        );
        Page<IndividualCustomer> userPage = new PageImpl<>(individualCustomers, PageRequest.of(page, pageSize), individualCustomers.size());

        List<IndividualCustomerDto> individualCustomerDtos = individualCustomers.stream().map(individualCustomerMapper::userToUserDto).toList();

        when(individualCustomerRepository.findAll(PageRequest.of(page, pageSize))).thenReturn(userPage);
        for (int i = 0; i < individualCustomers.size(); i++) {
            when(individualCustomerMapper.userToUserDto(individualCustomers.get(i))).thenReturn(individualCustomerDtos.get(i));
        }

        PageResponse<IndividualCustomerDto> foundAllUsers = userService.findAllUsers(page, pageSize);

        assertThat(foundAllUsers.getContent()).isEqualTo(individualCustomerDtos);
        assertThat(foundAllUsers.getPage()).isEqualTo(page);
        assertThat(foundAllUsers.getPageSize()).isEqualTo(pageSize);
        assertThat(foundAllUsers.getTotalElements()).isEqualTo(individualCustomers.size());
        assertThat(foundAllUsers.getTotalPages()).isEqualTo(1);

        verify(individualCustomerRepository).findAll(PageRequest.of(page, pageSize));
    }

    @Test
    void testFindAllUsersShouldReturnEmptyListWhenUsersUserNotExist() {
        int page = 0;
        int pageSize = 10;
        Page<IndividualCustomer> emptyPage = new PageImpl<>(List.of(), PageRequest.of(page, pageSize), 0);

        when(individualCustomerRepository.findAll(PageRequest.of(page, pageSize))).thenReturn(emptyPage);

        PageResponse<IndividualCustomerDto> foundAllUsers = userService.findAllUsers(page, pageSize);

        assertThat(foundAllUsers.getContent()).isEmpty();
        assertThat(foundAllUsers.getTotalElements()).isZero();
        verify(individualCustomerRepository).findAll(PageRequest.of(page, pageSize));
        verifyNoInteractions(individualCustomerMapper);
    }

    @Test
    void testFindUserByIdShouldReturnUserWhenUserFound() {
        String authId = UUID.randomUUID().toString();
        IndividualCustomer individualCustomer = new IndividualCustomer(authId, "Morgan", "Vera", "morgan.vera1993@example.com",
                DateUtil.asDate(LocalDate.of(2002, 1, 12)),
                "+12125550124",
                CustomerStatus.ACTIVE,
                new Address("6327 Park Blvd", "Chicago", "Cook County", "60601", StateCode.IL, CountryCode.US, HomeType.MAILING),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        IndividualCustomerDto individualCustomerDto = new IndividualCustomerDto(authId, "Morgan", "Vera", "morgan.vera1993@example.com",
                DateUtil.asDate(LocalDate.of(2002, 1, 12)), "+12125550124",
                CustomerStatus.ACTIVE,
                new AddressDto("6327 Park Blvd", "Chicago", "Cook County", "60601", StateCode.IL, CountryCode.US, HomeType.MAILING),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        when(individualCustomerRepository.findById(individualCustomer.getId())).thenReturn(Optional.of(individualCustomer));
        when(individualCustomerMapper.userToUserDto(individualCustomer)).thenReturn(individualCustomerDto);

        IndividualCustomerDto foundUser = userService.findUserById(individualCustomer.getId());

        assertEquals(individualCustomer.getEmail(), foundUser.email());
        assertEquals(individualCustomer.getFirstName(), foundUser.firstName());
        assertEquals(individualCustomer.getLastName(), foundUser.lastName());
        assertEquals(individualCustomer.getBirthday(), foundUser.birthday());
        assertEquals(individualCustomer.getCellPhoneNumber(), foundUser.cellPhoneNumber());
        assertEquals(individualCustomer.getAddress().getStreetName(), foundUser.address().streetName());
        assertEquals(individualCustomer.getAddress().getCity(), foundUser.address().city());
        assertEquals(individualCustomer.getAddress().getCounty(), foundUser.address().county());
        assertEquals(individualCustomer.getAddress().getZipcode(), foundUser.address().zipcode());
        assertEquals(individualCustomer.getAddress().getStateCode(), foundUser.address().stateCode());

        verify(individualCustomerRepository).findById(individualCustomer.getId());
        verify(individualCustomerMapper).userToUserDto(individualCustomer);
    }

    @Test
    void testFindUserByIdShouldThrowExceptionWhenUserIsNotFound() {
        String userId = UUID.randomUUID().toString();
        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> userService.findUserById(userId));
    }

    @Test
    void testFindUserByIdShouldThrowExceptionWhenUserIdIsBlank() {
        when(individualCustomerRepository.findById("")).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> userService.findUserById(""));
    }

    @Test
    void testFindUserByIdShouldThrowExceptionWhenUserIdIsNullable() {
        when(individualCustomerRepository.findById(null)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> userService.findUserById(null));

    }

    @Test
    void testFindUserByEmailShouldReturnUserWhenUserFoundAndEmailIsValid() {
        String authId = UUID.randomUUID().toString();
        IndividualCustomer individualCustomer = new IndividualCustomer(authId, "Liam", "James", "Carter", "liam.carter01@example.com", DateUtil.asDate(LocalDate.of(1994, 9, 25)), "+12025550101",
                CustomerStatus.ACTIVE,
                new Address("1184 Washington Ave", "Miami", "Miami-Dade County", "33101", StateCode.FL, CountryCode.US, HomeType.PRINCIPAL_OFFICE),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );
        IndividualCustomerDto individualCustomerDto = new IndividualCustomerDto(authId, "Liam", "James", "Carter", "liam.carter01@example.com",
                DateUtil.asDate(LocalDate.of(1994, 9, 25)),
                "+12025550101",
                CustomerStatus.ACTIVE,
                new AddressDto("1184 Washington Ave", "Miami", "Miami-Dade County", "33101", StateCode.FL, CountryCode.US, HomeType.PRINCIPAL_OFFICE),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        when(individualCustomerRepository.findByEmail(individualCustomer.getEmail())).thenReturn(Optional.of(individualCustomer));
        when(individualCustomerMapper.userToUserDto(individualCustomer)).thenReturn(individualCustomerDto);

        IndividualCustomerDto foundUser = userService.findUserByEmail(individualCustomer.getEmail());

        assertThat(foundUser).isEqualTo(individualCustomerDto);
        assertEquals(individualCustomer.getEmail(), foundUser.email());

        verify(individualCustomerRepository).findByEmail(individualCustomer.getEmail());
        verify(individualCustomerMapper).userToUserDto(individualCustomer);
    }

    @Test
    void testFindUserByEmailShouldThrowExceptionWhenUserIsNotFound() {
        String email = "sophie.grant84@example.com";
        when(individualCustomerRepository.findByEmail(email)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> userService.findUserByEmail(email));

        verify(individualCustomerRepository).findByEmail(email);
    }

    @Test
    void testFindUserByEmailShouldThrowExceptionWhenEmailIsBlank() {
        when(individualCustomerRepository.findByEmail("")).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> userService.findUserByEmail(""));

        verify(individualCustomerRepository).findByEmail("");
    }

    @Test
    void testFindUserByEmailShouldThrowExceptionWhenEmailIsNull() {
        when(individualCustomerRepository.findByEmail(null)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> userService.findUserByEmail(null));

        verify(individualCustomerRepository).findByEmail(null);
    }

    @Test
    void testFindUserByEmailShouldThrowExceptionWhenEmailIsNotValid() {
        String email = "emma.mitchell02example";
        when(individualCustomerRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findUserByEmail(email)).isInstanceOf(CustomerNotFoundException.class);

        verify(individualCustomerRepository).findByEmail(email);
    }

    @Test
    void testCreateUserShouldReturnUserWhenUserIsNotExist() {
        String authId = UUID.randomUUID().toString();

        CreateIndividualCustomerRequest createIndividualCustomerRequest = new CreateIndividualCustomerRequest(authId, "Emily", "Sophia", "Ramirez", "emily.ramirez24@example.com",
                DateUtil.asDate(LocalDate.of(1994, 12, 2)), "+12025550124",
                new AddressRequest("5207 Cedar Ave", "Rockford", "Winnebago County", "61101", StateCode.IL, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT
        );

        Address address = new Address("5207 Cedar Ave", "Rockford", "Winnebago County", "61101", StateCode.IL, CountryCode.US, HomeType.HOME);

        IndividualCustomer individualCustomer = new IndividualCustomer(authId, "Emily", "Sophia", "Ramirez", "emily.ramirez24@example.com",
                DateUtil.asDate(LocalDate.of(1994, 12, 2)), "+12025550124",
                CustomerStatus.ACTIVE,
                address,
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT
        );

        IndividualCustomerDto individualCustomerDto = new IndividualCustomerDto(authId, "Emily", "Sophia", "Ramirez",
                "emily.ramirez24@example.com", DateUtil.asDate(LocalDate.of(1994, 12, 2)),
                "+12025550124", CustomerStatus.ACTIVE,
                new AddressDto("5207 Cedar Ave", "Rockford", "Winnebago County", "61101", StateCode.IL, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN);

        when(individualCustomerRepository.existsByAuthId(authId)).thenReturn(false);
        when(individualCustomerRepository.existsByEmail(createIndividualCustomerRequest.email())).thenReturn(false);
        when(addressMapper.addressRequestToAddress(createIndividualCustomerRequest.address())).thenReturn(address);
        when(individualCustomerRepository.saveAndFlush(individualCustomer)).thenReturn(individualCustomer);
        when(individualCustomerMapper.userToUserDto(individualCustomer)).thenReturn(individualCustomerDto);

        IndividualCustomerDto createdIndividualCustomerDto = userService.createUser(createIndividualCustomerRequest);

        assertEquals(individualCustomer.getEmail(), createdIndividualCustomerDto.email());
        assertEquals(individualCustomer.getFirstName(), createdIndividualCustomerDto.firstName());
        assertEquals(individualCustomer.getMiddleName(), createdIndividualCustomerDto.middleName());
        assertEquals(individualCustomer.getLastName(), createdIndividualCustomerDto.lastName());
        assertEquals(individualCustomer.getBirthday(), createdIndividualCustomerDto.birthday());
        assertEquals(individualCustomer.getCellPhoneNumber(), createdIndividualCustomerDto.cellPhoneNumber());
        assertEquals(individualCustomer.getAddress().getStreetName(), createdIndividualCustomerDto.address().streetName());
        assertEquals(individualCustomer.getAddress().getCity(), createdIndividualCustomerDto.address().city());
        assertEquals(individualCustomer.getAddress().getCounty(), createdIndividualCustomerDto.address().county());
        assertEquals(individualCustomer.getAddress().getZipcode(), createdIndividualCustomerDto.address().zipcode());
        assertEquals(individualCustomer.getAddress().getStateCode(), createdIndividualCustomerDto.address().stateCode());

        verify(individualCustomerRepository).existsByAuthId(authId);
        verify(individualCustomerRepository).existsByEmail(createIndividualCustomerRequest.email());
        verify(addressMapper).addressRequestToAddress(createIndividualCustomerRequest.address());
        verify(individualCustomerRepository).saveAndFlush(individualCustomer);
        verify(individualCustomerMapper).userToUserDto(individualCustomer);
    }

    @Test
    void testCreateUserShouldThrowExceptionWhenUserEmailIsExist() {
        String authId = UUID.randomUUID().toString();

        CreateIndividualCustomerRequest createIndividualCustomerRequest = new CreateIndividualCustomerRequest(authId, "Lucas", "", "William",
                "lucas.turner09@example.com", DateUtil.asDate(LocalDate.of(1984, 2, 25)),
                "+12025550109",
                new AddressRequest("5828 Park Blvd", "Colorado Springs", "El Paso County", "80903", StateCode.CO, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.US_CITIZEN
        );

        when(individualCustomerRepository.existsByEmail(createIndividualCustomerRequest.email())).thenReturn(true);
        assertThatThrownBy(() -> userService.createUser(createIndividualCustomerRequest))
                .isInstanceOf(CreateCustomerException.class)
                .hasMessage("Email already exists!");

        verify(individualCustomerRepository, never()).saveAndFlush(any());
    }


    @Test
    void testCreateUserShouldThrowExceptionWhenUserAuthIdIsExist() {
        String authId = UUID.randomUUID().toString();
        CreateIndividualCustomerRequest createIndividualCustomerRequest = new CreateIndividualCustomerRequest(authId, "Amelia", "", "Hayes",
                "amelia.hayes@example.com", DateUtil.asDate(LocalDate.of(2003, 1, 27)),
                "+16029985279",
                new AddressRequest("3025 Madison Ave", "Phoenix", "Maricopa County", "85001", StateCode.AZ, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.TEMPORARY_RESIDENT
        );
        when(individualCustomerRepository.existsByAuthId(authId)).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(createIndividualCustomerRequest))
                .isInstanceOf(CreateCustomerException.class)
                .hasMessage("AuthId already exists!");
        verify(individualCustomerRepository, never()).saveAndFlush(any());
    }

    @Test
    void testUpdateUserByIdShouldReturnUserWhenUserIsUpdated() {
        String userId = UUID.randomUUID().toString();
        String authId = UUID.randomUUID().toString();

        IndividualCustomerUpdateRequest individualCustomerUpdateRequest = new IndividualCustomerUpdateRequest(
                "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                new AddressRequest("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN

        );

        IndividualCustomer individualCustomer = new IndividualCustomer(userId, authId, "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                CustomerStatus.ACTIVE,
                new Address("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        IndividualCustomerDto individualCustomerDto = new IndividualCustomerDto(userId, authId, "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                CustomerStatus.ACTIVE,
                new AddressDto("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN);


        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.of(individualCustomer));
        when(individualCustomerRepository.saveAndFlush(individualCustomer)).thenReturn(individualCustomer);
        when(individualCustomerMapper.userToUserDto(individualCustomer)).thenReturn(individualCustomerDto);

        IndividualCustomerDto updatedUser = userService.updateUserById(userId, individualCustomerUpdateRequest);

        assertEquals(individualCustomer.getEmail(), updatedUser.email());
        assertEquals(individualCustomer.getFirstName(), updatedUser.firstName());
        assertEquals(individualCustomer.getMiddleName(), updatedUser.middleName());
        assertEquals(individualCustomer.getLastName(), updatedUser.lastName());
        assertEquals(individualCustomer.getBirthday(), updatedUser.birthday());
        assertEquals(individualCustomer.getCellPhoneNumber(), updatedUser.cellPhoneNumber());
        assertEquals(individualCustomer.getAddress().getStreetName(), updatedUser.address().streetName());
        assertEquals(individualCustomer.getAddress().getCity(), updatedUser.address().city());
        assertEquals(individualCustomer.getAddress().getCounty(), updatedUser.address().county());
        assertEquals(individualCustomer.getAddress().getZipcode(), updatedUser.address().zipcode());
        assertEquals(individualCustomer.getAddress().getStateCode(), updatedUser.address().stateCode());

        verify(individualCustomerRepository).findById(userId);
        verify(individualCustomerRepository).saveAndFlush(individualCustomer);
        verify(individualCustomerMapper).userToUserDto(individualCustomer);
    }

    @Test
    void testUpdateUserByIdShouldThrowExceptionWhenUserIsNotExist() {
        String userId = UUID.randomUUID().toString();

        IndividualCustomerUpdateRequest individualCustomerUpdateRequest = new IndividualCustomerUpdateRequest(
                "Liam", "Reese", "Howard", "liamhoward1980@example.com",
                DateUtil.asDate(LocalDate.of(1980, 7, 13)), "+1 (626) 710-8686",
                new AddressRequest("8769 Park Blvd", "Sacramento", "Sacramento County", "95814", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> userService.updateUserById(userId, individualCustomerUpdateRequest));

        verify(individualCustomerRepository).findById(userId);
    }

    @Test
    void testUpdateUserByIdShouldThrowExceptionWhenIsNullable() {
        String userId = UUID.randomUUID().toString();
        String authId = UUID.randomUUID().toString();

        IndividualCustomer individualCustomer = new IndividualCustomer(userId, authId, "Zoe", "", "Phillips", "zoephillips1978@example.com",
                DateUtil.asDate(LocalDate.of(1978, 3, 6)), "+1 (624) 256-3621",
                CustomerStatus.ACTIVE,
                new Address("4445 Lakeview Dr", "Buffalo", "Erie County", "11201", StateCode.NY, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.TEMPORARY_RESIDENT
        );

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.of(individualCustomer));

        assertThrows(Exception.class, () -> userService.updateUserById(userId, null));
        verify(individualCustomerRepository).findById(userId);
    }


    @Test
    void testDeleteUserByIdShouldRemoveUserWhenUserExists() {
        String userId = UUID.randomUUID().toString();
        String authId = UUID.randomUUID().toString();

        IndividualCustomer individualCustomer = new IndividualCustomer(userId, authId, "Jacob", "", "Ward", "jacobward1964@example.com",
                DateUtil.asDate(LocalDate.of(1964, 7, 18)), "+1 (813) 848-8973",
                CustomerStatus.ACTIVE,
                new Address("4102 Pine St", "Tampa", "Hillsborough County", "33602", StateCode.FL, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.of(individualCustomer));
        doNothing().when(individualCustomerRepository).delete(individualCustomer);

        userService.deleteUserById(userId);

        verify(individualCustomerRepository).delete(individualCustomer);
    }

    @Test
    void testDeleteUserByIdShouldThrowExceptionWhenUserNotExist() {
        String userId = UUID.randomUUID().toString();

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> userService.deleteUserById(userId));

        verify(individualCustomerRepository).findById(userId);
    }

    @Test
    void testDeleteUserByIdShouldThrowExceptionWhenIdIsNullable() {
        String userId = null;

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> userService.deleteUserById(userId));

        verify(individualCustomerRepository).findById(userId);
    }

    @Test
    void testDeleteUserByIdShouldThrowExceptionWhenIdIsBlanked() {
        String userId = "";

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> userService.deleteUserById(userId));

        verify(individualCustomerRepository).findById(userId);
    }

    @Test
    void testChangeUserStatusByIdShouldReturnUserWhenUserExists() {

        String userId = UUID.randomUUID().toString();
        String authId = UUID.randomUUID().toString();

        ChangeCustomerStatusRequest changeCustomerStatusRequest = new ChangeCustomerStatusRequest(CustomerStatus.SUSPENDED);
        IndividualCustomer individualCustomer = new IndividualCustomer(userId, authId, "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                CustomerStatus.SUSPENDED,
                new Address("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT
        );

        IndividualCustomerDto individualCustomerDto = new IndividualCustomerDto(userId, authId, "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                CustomerStatus.SUSPENDED,
                new AddressDto("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT);

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.of(individualCustomer));
        when(individualCustomerRepository.saveAndFlush(individualCustomer)).thenReturn(individualCustomer);
        when(individualCustomerMapper.userToUserDto(individualCustomer)).thenReturn(individualCustomerDto);

        IndividualCustomerDto savedUser = userService.changeUserStatus(userId, changeCustomerStatusRequest);

        assertEquals(individualCustomerDto.customerStatus(), savedUser.customerStatus());
        assertEquals(individualCustomer.getCustomerStatus(), savedUser.customerStatus());

        verify(individualCustomerRepository).findById(userId);
        verify(individualCustomerRepository).saveAndFlush(individualCustomer);
        verify(individualCustomerMapper).userToUserDto(individualCustomer);
    }

    @Test
    void testChangeUserStatusByIdShouldThrowExceptionWhenUserNotExist() {
        String userId = UUID.randomUUID().toString();
        ChangeCustomerStatusRequest changeCustomerStatusRequest = new ChangeCustomerStatusRequest(CustomerStatus.INACTIVE);

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> userService.changeUserStatus(userId, changeCustomerStatusRequest));

        verify(individualCustomerRepository).findById(userId);
    }

    @Test
    void testChangeUserStatusByIdShouldThrowExceptionWhenIdIsBlank() {
        String userId = "";
        ChangeCustomerStatusRequest changeCustomerStatusRequest = new ChangeCustomerStatusRequest(CustomerStatus.DELETED);

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> userService.changeUserStatus(userId, changeCustomerStatusRequest));

        verify(individualCustomerRepository).findById(userId);
    }

    @Test
    void testChangeUserStatusByIdShouldThrowExceptionWhenIdIsNull() {
        String userId = null;
        ChangeCustomerStatusRequest changeCustomerStatusRequest = new ChangeCustomerStatusRequest(CustomerStatus.DELETED);

        when(individualCustomerRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> userService.changeUserStatus(userId, changeCustomerStatusRequest));

        verify(individualCustomerRepository).findById(userId);
    }
}