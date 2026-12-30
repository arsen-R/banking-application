package com.arsen.userservice.service;

import com.arsen.userservice.exception.CreateUserException;
import com.arsen.userservice.exception.UserNotFoundException;
import com.arsen.userservice.model.dto.AddressDto;
import com.arsen.userservice.model.dto.UserDto;
import com.arsen.userservice.model.entity.Address;
import com.arsen.userservice.model.entity.User;
import com.arsen.userservice.model.enums.UserStatus;
import com.arsen.userservice.model.mapper.AddressMapper;
import com.arsen.userservice.model.mapper.UserMapper;
import com.arsen.userservice.model.request.ChangeUserStatusRequest;
import com.arsen.userservice.model.request.CreateUserRequest;
import com.arsen.userservice.model.request.UserUpdateRequest;
import com.arsen.userservice.model.response.PageResponse;
import com.arsen.userservice.repository.UserRepository;
import com.arsen.userservice.util.DateUtil;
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
class UserServiceImplTest {
    @InjectMocks
    private UserServiceImpl userService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private AddressMapper addressMapper;

    @Test
    void testFindAllUsersShouldReturnAllUsersWhenUsersAreFound() {
        int page = 0;
        int pageSize = 4;
        List<User> users = List.of(
                new User(UUID.randomUUID().toString(), "Wei", "Chen", "weichen1989@example.test",
                        DateUtil.asDate(LocalDate.of(1989, 1, 12)), "+17502277201",
                        UserStatus.ACTIVE,
                        new Address("5828 Park Blvd", "Colorado Springs", "El Paso County", "80903", StateCode.CO, CountryCode.US, HomeType.HOME),
                        CountryCode.US,
                        ResidencyStatus.US_CITIZEN
                ),
                new User(UUID.randomUUID().toString(), "Maria", "Rodriguez", "maria.rodriguez@example.test",
                        DateUtil.asDate(LocalDate.of(1987, 8, 12)), "+12149872654",
                        UserStatus.ACTIVE,
                        new Address("4630 Madison Ave", "Dallas", "Dallas County", "75201", StateCode.TX, CountryCode.US, HomeType.HOME),
                        CountryCode.CO,
                        ResidencyStatus.TEMPORARY_RESIDENT
                ),
                new User(UUID.randomUUID().toString(), "Sofia", "Rossi", "sofia.rossi@example.test",
                        DateUtil.asDate(LocalDate.of(1996, 10, 26)), "+17922962139",
                        UserStatus.ACTIVE,
                        new Address("6648 Lincoln St", "Apt 9090", "Chicago", "Cook County", "60601", StateCode.IL, CountryCode.US, HomeType.MAILING),
                        CountryCode.UK,
                        ResidencyStatus.US_CITIZEN
                ),
                new User(UUID.randomUUID().toString(), "Jack", "Jordan", "Griffin",
                        "jack.jordan.griffin@example.test", DateUtil.asDate(LocalDate.of(1967, 7, 30)),
                        "+13674796820", UserStatus.ACTIVE,
                        new Address("4273 Main St", "Seattle", "Dallas County", "98101", StateCode.WA, CountryCode.US, HomeType.PRINCIPAL_OFFICE),
                        CountryCode.US,
                        ResidencyStatus.US_CITIZEN
                )
        );
        Page<User> userPage = new PageImpl<>(users, PageRequest.of(page, pageSize), users.size());

        List<UserDto> userDtos = users.stream().map(userMapper::userToUserDto).toList();

        when(userRepository.findAll(PageRequest.of(page, pageSize))).thenReturn(userPage);
        for (int i = 0; i < users.size(); i++) {
            when(userMapper.userToUserDto(users.get(i))).thenReturn(userDtos.get(i));
        }

        PageResponse<UserDto> foundAllUsers = userService.findAllUsers(page, pageSize);

        assertThat(foundAllUsers.getContent()).isEqualTo(userDtos);
        assertThat(foundAllUsers.getPage()).isEqualTo(page);
        assertThat(foundAllUsers.getPageSize()).isEqualTo(pageSize);
        assertThat(foundAllUsers.getTotalElements()).isEqualTo(users.size());
        assertThat(foundAllUsers.getTotalPages()).isEqualTo(1);

        verify(userRepository).findAll(PageRequest.of(page, pageSize));
    }

    @Test
    void testFindAllUsersShouldReturnEmptyListWhenUsersUserNotExist() {
        int page = 0;
        int pageSize = 10;
        Page<User> emptyPage = new PageImpl<>(List.of(), PageRequest.of(page, pageSize), 0);

        when(userRepository.findAll(PageRequest.of(page, pageSize))).thenReturn(emptyPage);

        PageResponse<UserDto> foundAllUsers = userService.findAllUsers(page, pageSize);

        assertThat(foundAllUsers.getContent()).isEmpty();
        assertThat(foundAllUsers.getTotalElements()).isZero();
        verify(userRepository).findAll(PageRequest.of(page, pageSize));
        verifyNoInteractions(userMapper);
    }

    @Test
    void testFindUserByIdShouldReturnUserWhenUserFound() {
        String authId = UUID.randomUUID().toString();
        User user = new User(authId, "Morgan", "Vera", "morgan.vera1993@example.com",
                DateUtil.asDate(LocalDate.of(2002, 1, 12)),
                "+12125550124",
                UserStatus.ACTIVE,
                new Address("6327 Park Blvd", "Chicago", "Cook County", "60601", StateCode.IL, CountryCode.US, HomeType.MAILING),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        UserDto userDto = new UserDto(authId, "Morgan", "Vera", "morgan.vera1993@example.com",
                DateUtil.asDate(LocalDate.of(2002, 1, 12)), "+12125550124",
                UserStatus.ACTIVE,
                new AddressDto("6327 Park Blvd", "Chicago", "Cook County", "60601", StateCode.IL, CountryCode.US, HomeType.MAILING),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userMapper.userToUserDto(user)).thenReturn(userDto);

        UserDto foundUser = userService.findUserById(user.getId());

        assertEquals(user.getEmail(), foundUser.email());
        assertEquals(user.getFirstName(), foundUser.firstName());
        assertEquals(user.getLastName(), foundUser.lastName());
        assertEquals(user.getBirthday(), foundUser.birthday());
        assertEquals(user.getCellPhoneNumber(), foundUser.cellPhoneNumber());
        assertEquals(user.getAddress().getStreetName(), foundUser.address().streetName());
        assertEquals(user.getAddress().getCity(), foundUser.address().city());
        assertEquals(user.getAddress().getCounty(), foundUser.address().county());
        assertEquals(user.getAddress().getZipcode(), foundUser.address().zipcode());
        assertEquals(user.getAddress().getStateCode(), foundUser.address().stateCode());

        verify(userRepository).findById(user.getId());
        verify(userMapper).userToUserDto(user);
    }

    @Test
    void testFindUserByIdShouldThrowExceptionWhenUserIsNotFound() {
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findUserById(userId));
    }

    @Test
    void testFindUserByIdShouldThrowExceptionWhenUserIdIsBlank() {
        when(userRepository.findById("")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.findUserById(""));
    }

    @Test
    void testFindUserByIdShouldThrowExceptionWhenUserIdIsNullable() {
        when(userRepository.findById(null)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.findUserById(null));

    }

    @Test
    void testFindUserByEmailShouldReturnUserWhenUserFoundAndEmailIsValid() {
        String authId = UUID.randomUUID().toString();
        User user = new User(authId, "Liam", "James", "Carter", "liam.carter01@example.com", DateUtil.asDate(LocalDate.of(1994, 9, 25)), "+12025550101",
                UserStatus.ACTIVE,
                new Address("1184 Washington Ave", "Miami", "Miami-Dade County", "33101", StateCode.FL, CountryCode.US, HomeType.PRINCIPAL_OFFICE),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );
        UserDto userDto = new UserDto(authId, "Liam", "James", "Carter", "liam.carter01@example.com",
                DateUtil.asDate(LocalDate.of(1994, 9, 25)),
                "+12025550101",
                UserStatus.ACTIVE,
                new AddressDto("1184 Washington Ave", "Miami", "Miami-Dade County", "33101", StateCode.FL, CountryCode.US, HomeType.PRINCIPAL_OFFICE),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userMapper.userToUserDto(user)).thenReturn(userDto);

        UserDto foundUser = userService.findUserByEmail(user.getEmail());

        assertThat(foundUser).isEqualTo(userDto);
        assertEquals(user.getEmail(), foundUser.email());

        verify(userRepository).findByEmail(user.getEmail());
        verify(userMapper).userToUserDto(user);
    }

    @Test
    void testFindUserByEmailShouldThrowExceptionWhenUserIsNotFound() {
        String email = "sophie.grant84@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.findUserByEmail(email));

        verify(userRepository).findByEmail(email);
    }

    @Test
    void testFindUserByEmailShouldThrowExceptionWhenEmailIsBlank() {
        when(userRepository.findByEmail("")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.findUserByEmail(""));

        verify(userRepository).findByEmail("");
    }

    @Test
    void testFindUserByEmailShouldThrowExceptionWhenEmailIsNull() {
        when(userRepository.findByEmail(null)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.findUserByEmail(null));

        verify(userRepository).findByEmail(null);
    }

    @Test
    void testFindUserByEmailShouldThrowExceptionWhenEmailIsNotValid() {
        String email = "emma.mitchell02example";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findUserByEmail(email)).isInstanceOf(UserNotFoundException.class);

        verify(userRepository).findByEmail(email);
    }

    @Test
    void testCreateUserShouldReturnUserWhenUserIsNotExist() {
        String authId = UUID.randomUUID().toString();

        CreateUserRequest createUserRequest = new CreateUserRequest(authId, "Emily", "Sophia", "Ramirez", "emily.ramirez24@example.com",
                DateUtil.asDate(LocalDate.of(1994, 12, 2)), "+12025550124",
                new AddressRequest("5207 Cedar Ave", "Rockford", "Winnebago County", "61101", StateCode.IL, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT
        );

        Address address = new Address("5207 Cedar Ave", "Rockford", "Winnebago County", "61101", StateCode.IL, CountryCode.US, HomeType.HOME);

        User user = new User(authId, "Emily", "Sophia", "Ramirez", "emily.ramirez24@example.com",
                DateUtil.asDate(LocalDate.of(1994, 12, 2)), "+12025550124",
                UserStatus.ACTIVE,
                address,
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT
        );

        UserDto userDto = new UserDto(authId, "Emily", "Sophia", "Ramirez",
                "emily.ramirez24@example.com", DateUtil.asDate(LocalDate.of(1994, 12, 2)),
                "+12025550124", UserStatus.ACTIVE,
                new AddressDto("5207 Cedar Ave", "Rockford", "Winnebago County", "61101", StateCode.IL, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN);

        when(userRepository.existsByAuthId(authId)).thenReturn(false);
        when(userRepository.existsByEmail(createUserRequest.email())).thenReturn(false);
        when(addressMapper.addressRequestToAddress(createUserRequest.address())).thenReturn(address);
        when(userRepository.saveAndFlush(user)).thenReturn(user);
        when(userMapper.userToUserDto(user)).thenReturn(userDto);

        UserDto createdUserDto = userService.createUser(createUserRequest);

        assertEquals(user.getEmail(), createdUserDto.email());
        assertEquals(user.getFirstName(), createdUserDto.firstName());
        assertEquals(user.getMiddleName(), createdUserDto.middleName());
        assertEquals(user.getLastName(), createdUserDto.lastName());
        assertEquals(user.getBirthday(), createdUserDto.birthday());
        assertEquals(user.getCellPhoneNumber(), createdUserDto.cellPhoneNumber());
        assertEquals(user.getAddress().getStreetName(), createdUserDto.address().streetName());
        assertEquals(user.getAddress().getCity(), createdUserDto.address().city());
        assertEquals(user.getAddress().getCounty(), createdUserDto.address().county());
        assertEquals(user.getAddress().getZipcode(), createdUserDto.address().zipcode());
        assertEquals(user.getAddress().getStateCode(), createdUserDto.address().stateCode());

        verify(userRepository).existsByAuthId(authId);
        verify(userRepository).existsByEmail(createUserRequest.email());
        verify(addressMapper).addressRequestToAddress(createUserRequest.address());
        verify(userRepository).saveAndFlush(user);
        verify(userMapper).userToUserDto(user);
    }

    @Test
    void testCreateUserShouldThrowExceptionWhenUserEmailIsExist() {
        String authId = UUID.randomUUID().toString();

        CreateUserRequest createUserRequest = new CreateUserRequest(authId, "Lucas", "", "William",
                "lucas.turner09@example.com", DateUtil.asDate(LocalDate.of(1984, 2, 25)),
                "+12025550109",
                new AddressRequest("5828 Park Blvd", "Colorado Springs", "El Paso County", "80903", StateCode.CO, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.US_CITIZEN
        );

        when(userRepository.existsByEmail(createUserRequest.email())).thenReturn(true);
        assertThatThrownBy(() -> userService.createUser(createUserRequest))
                .isInstanceOf(CreateUserException.class)
                .hasMessage("Email already exists!");

        verify(userRepository, never()).saveAndFlush(any());
    }


    @Test
    void testCreateUserShouldThrowExceptionWhenUserAuthIdIsExist() {
        String authId = UUID.randomUUID().toString();
        CreateUserRequest createUserRequest = new CreateUserRequest(authId, "Amelia", "", "Hayes",
                "amelia.hayes@example.com", DateUtil.asDate(LocalDate.of(2003, 1, 27)),
                "+16029985279",
                new AddressRequest("3025 Madison Ave", "Phoenix", "Maricopa County", "85001", StateCode.AZ, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.TEMPORARY_RESIDENT
        );
        when(userRepository.existsByAuthId(authId)).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(createUserRequest))
                .isInstanceOf(CreateUserException.class)
                .hasMessage("AuthId already exists!");
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void testUpdateUserByIdShouldReturnUserWhenUserIsUpdated() {
        String userId = UUID.randomUUID().toString();
        String authId = UUID.randomUUID().toString();

        UserUpdateRequest userUpdateRequest = new UserUpdateRequest(
                "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                new AddressRequest("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN

        );

        User user = new User(userId, authId, "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                UserStatus.ACTIVE,
                new Address("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        UserDto userDto = new UserDto(userId, authId, "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                UserStatus.ACTIVE,
                new AddressDto("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN);


        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.saveAndFlush(user)).thenReturn(user);
        when(userMapper.userToUserDto(user)).thenReturn(userDto);

        UserDto updatedUser = userService.updateUserById(userId, userUpdateRequest);

        assertEquals(user.getEmail(), updatedUser.email());
        assertEquals(user.getFirstName(), updatedUser.firstName());
        assertEquals(user.getMiddleName(), updatedUser.middleName());
        assertEquals(user.getLastName(), updatedUser.lastName());
        assertEquals(user.getBirthday(), updatedUser.birthday());
        assertEquals(user.getCellPhoneNumber(), updatedUser.cellPhoneNumber());
        assertEquals(user.getAddress().getStreetName(), updatedUser.address().streetName());
        assertEquals(user.getAddress().getCity(), updatedUser.address().city());
        assertEquals(user.getAddress().getCounty(), updatedUser.address().county());
        assertEquals(user.getAddress().getZipcode(), updatedUser.address().zipcode());
        assertEquals(user.getAddress().getStateCode(), updatedUser.address().stateCode());

        verify(userRepository).findById(userId);
        verify(userRepository).saveAndFlush(user);
        verify(userMapper).userToUserDto(user);
    }

    @Test
    void testUpdateUserByIdShouldThrowExceptionWhenUserIsNotExist() {
        String userId = UUID.randomUUID().toString();

        UserUpdateRequest userUpdateRequest = new UserUpdateRequest(
                "Liam", "Reese", "Howard", "liamhoward1980@example.com",
                DateUtil.asDate(LocalDate.of(1980, 7, 13)), "+1 (626) 710-8686",
                new AddressRequest("8769 Park Blvd", "Sacramento", "Sacramento County", "95814", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.updateUserById(userId, userUpdateRequest));

        verify(userRepository).findById(userId);
    }

    @Test
    void testUpdateUserByIdShouldThrowExceptionWhenIsNullable() {
        String userId = UUID.randomUUID().toString();
        String authId = UUID.randomUUID().toString();

        User user = new User(userId, authId, "Zoe", "", "Phillips", "zoephillips1978@example.com",
                DateUtil.asDate(LocalDate.of(1978, 3, 6)), "+1 (624) 256-3621",
                UserStatus.ACTIVE,
                new Address("4445 Lakeview Dr", "Buffalo", "Erie County", "11201", StateCode.NY, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.TEMPORARY_RESIDENT
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        assertThrows(Exception.class, () -> userService.updateUserById(userId, null));
        verify(userRepository).findById(userId);
    }


    @Test
    void testDeleteUserByIdShouldRemoveUserWhenUserExists() {
        String userId = UUID.randomUUID().toString();
        String authId = UUID.randomUUID().toString();

        User user = new User(userId, authId, "Jacob", "", "Ward", "jacobward1964@example.com",
                DateUtil.asDate(LocalDate.of(1964, 7, 18)), "+1 (813) 848-8973",
                UserStatus.ACTIVE,
                new Address("4102 Pine St", "Tampa", "Hillsborough County", "33602", StateCode.FL, CountryCode.US, HomeType.HOME),
                CountryCode.US,
                ResidencyStatus.US_CITIZEN
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        userService.deleteUserById(userId);

        verify(userRepository).delete(user);
    }

    @Test
    void testDeleteUserByIdShouldThrowExceptionWhenUserNotExist() {
        String userId = UUID.randomUUID().toString();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUserById(userId));

        verify(userRepository).findById(userId);
    }

    @Test
    void testDeleteUserByIdShouldThrowExceptionWhenIdIsNullable() {
        String userId = null;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUserById(userId));

        verify(userRepository).findById(userId);
    }

    @Test
    void testDeleteUserByIdShouldThrowExceptionWhenIdIsBlanked() {
        String userId = "";

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUserById(userId));

        verify(userRepository).findById(userId);
    }

    @Test
    void testChangeUserStatusByIdShouldReturnUserWhenUserExists() {

        String userId = UUID.randomUUID().toString();
        String authId = UUID.randomUUID().toString();

        ChangeUserStatusRequest changeUserStatusRequest = new ChangeUserStatusRequest(UserStatus.SUSPENDED);
        User user = new User(userId, authId, "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                UserStatus.SUSPENDED,
                new Address("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT
        );

        UserDto userDto = new UserDto(userId, authId, "Ava", "", "Gray", "avagray1971@example.com",
                DateUtil.asDate(LocalDate.of(1971, 1, 23)), "+1 (626) 256-3621",
                UserStatus.SUSPENDED,
                new AddressDto("7016 Madison Ave", "Los Angeles", "Los Angeles County", "90001", StateCode.CA, CountryCode.US, HomeType.HOME),
                CountryCode.UK,
                ResidencyStatus.PERMANENT_RESIDENT);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.saveAndFlush(user)).thenReturn(user);
        when(userMapper.userToUserDto(user)).thenReturn(userDto);

        UserDto savedUser = userService.changeUserStatus(userId, changeUserStatusRequest);

        assertEquals(userDto.userStatus(), savedUser.userStatus());
        assertEquals(user.getUserStatus(), savedUser.userStatus());

        verify(userRepository).findById(userId);
        verify(userRepository).saveAndFlush(user);
        verify(userMapper).userToUserDto(user);
    }

    @Test
    void testChangeUserStatusByIdShouldThrowExceptionWhenUserNotExist() {
        String userId = UUID.randomUUID().toString();
        ChangeUserStatusRequest changeUserStatusRequest = new ChangeUserStatusRequest(UserStatus.INACTIVE);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.changeUserStatus(userId, changeUserStatusRequest));

        verify(userRepository).findById(userId);
    }

    @Test
    void testChangeUserStatusByIdShouldThrowExceptionWhenIdIsBlank() {
        String userId = "";
        ChangeUserStatusRequest changeUserStatusRequest = new ChangeUserStatusRequest(UserStatus.DELETED);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.changeUserStatus(userId, changeUserStatusRequest));

        verify(userRepository).findById(userId);
    }

    @Test
    void testChangeUserStatusByIdShouldThrowExceptionWhenIdIsNull() {
        String userId = null;
        ChangeUserStatusRequest changeUserStatusRequest = new ChangeUserStatusRequest(UserStatus.DELETED);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.changeUserStatus(userId, changeUserStatusRequest));

        verify(userRepository).findById(userId);
    }
}