package com.arsen.userservice.repository;

import com.arsen.userservice.model.entity.Role;
import com.arsen.userservice.model.entity.User;
import com.arsen.userservice.model.enums.RoleName;
import com.arsen.userservice.util.DateUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;


    private Role customerRole;
    private Role adminRole;
    private Role employeeRole;

    @BeforeEach
    void setUp() {
        customerRole = new Role(RoleName.CUSTOMER);
        adminRole = new Role(RoleName.ADMIN);
        employeeRole = new Role(RoleName.EMPLOYEE);
    }

    @Test
    void testFindUserByEmailShouldReturnUserWhenFoundByEmail() {
        String authId = UUID.randomUUID().toString();
        User user = userRepository.save(new User(authId, "Maria", "Rodriguez", "maria.rodriguez@example.test", DateUtil.asDate(LocalDate.of(1991, 8, 29)), "+12125550102", Set.of()));

        Optional<User> savedUser = userRepository.findByEmail("maria.rodriguez@example.test");

        assertTrue(savedUser.isPresent());
        assertEquals(user.getId(), savedUser.get().getId());
        assertEquals(user.getFirstName(), savedUser.get().getFirstName());
        assertEquals(user.getLastName(), savedUser.get().getLastName());
        assertEquals(user.getBirthday(), savedUser.get().getBirthday());
        assertEquals(user.getCellPhoneNumber(), savedUser.get().getCellPhoneNumber());
        assertEquals(user.getRoles(), savedUser.get().getRoles());
    }

    @Test
    void testFindUserByEmailShouldReturnEmptyWhenEmailNotFound() {
        String authId = UUID.randomUUID().toString();
        userRepository.save(new User(authId, "Sofia", "Rossi", "sofia.rossi@example.test", DateUtil.asDate(LocalDate.of(2003, 12, 31)), "+12125550110", Set.of(customerRole)));

        Optional<User> savedUser = userRepository.findByEmail("mario.rodriguez@example.com");

        assertTrue(savedUser.isEmpty());
    }


    @Test
    void testFindUserByAuthIdShouldReturnUserWhenAuthIdFound() {
        String authId = UUID.randomUUID().toString();

        User user = new User(authId, "Morgan", "Vera", "morgan.vera1993@example.com", DateUtil.asDate(LocalDate.of(1999, 6, 2)), "+12125550124", Set.of(customerRole));
        userRepository.save(user);

        Optional<User> savedUser = userRepository.findByAuthId(authId);

        assertTrue(savedUser.isPresent());
        assertEquals(user.getId(), savedUser.get().getId());
        assertEquals(user.getFirstName(), savedUser.get().getFirstName());
        assertEquals(user.getLastName(), savedUser.get().getLastName());
        assertEquals(user.getBirthday(), savedUser.get().getBirthday());
        assertEquals(user.getCellPhoneNumber(), savedUser.get().getCellPhoneNumber());
        assertEquals(user.getRoles(), savedUser.get().getRoles());
    }

    @Test
    void testFindUserByAuthIdShouldReturnNullWhenAuthIdNotFound() {
        String authId = UUID.randomUUID().toString();
        String fakeAuthId = UUID.randomUUID().toString();
        userRepository.save(new User(authId, "Samuel", "Adeyemi", "david.kim@example.com", DateUtil.asDate(LocalDate.of(1979, 3, 10)), "+12125550124", Set.of(customerRole)));

        Optional<User> savedUser = userRepository.findByAuthId(fakeAuthId);

        assertTrue(savedUser.isEmpty());
    }


    @Test
    void testExistsUserByAuthIdShouldReturnTrueWhenAuthIdExists() {
        String authId = UUID.randomUUID().toString();
        userRepository.save(new User(authId, "Noah", "Williams", "noah.williams@example.test", DateUtil.asDate(LocalDate.of(1965, 5, 21)), "+12125550116", Set.of(employeeRole)));

        boolean isUserExistsByAuthId = userRepository.existsByAuthId(authId);

        assertTrue(isUserExistsByAuthId);
    }

    @Test
    void testExistsUserByAuthIdShouldReturnFalseWhenAuthIdNotExists() {
        String authId = UUID.randomUUID().toString();
        String anotherAuthId = UUID.randomUUID().toString();
        userRepository.save(new User(authId, "Yuki", "Tanaka", "yuki.tanaka@example.test", DateUtil.asDate(LocalDate.of(1992, 9, 21)), "+12125550114", Set.of(employeeRole, adminRole)));

        boolean isUserExistsByAuthId = userRepository.existsByAuthId(anotherAuthId);

        assertFalse(isUserExistsByAuthId);
    }

    @Test
    void testExistsUserByEmailShouldReturnTrueWhenEmailExists() {
        String authId = UUID.randomUUID().toString();
        userRepository.save(new User(authId, "Noah", "Williams", "noah.williams@example.test", DateUtil.asDate(LocalDate.of(1955, 1, 11)), "+12125550116", Set.of(employeeRole)));

        boolean isUserExistsByAuthId = userRepository.existsByEmail("noah.williams@example.test");

        assertTrue(isUserExistsByAuthId);
    }

    @Test
    void testExistsUserByEmailShouldReturnFalseWhenEmailNotExists() {
        String authId = UUID.randomUUID().toString();
        userRepository.save(new User(authId, "Lucia", "Cabello", "lucia.cabello@example.test", DateUtil.asDate(LocalDate.of(1993, 2, 21)), "+12125550114", Set.of(employeeRole, adminRole)));

        boolean isUserExistsByAuthId = userRepository.existsByEmail("brett.hunt@example.test");

        assertFalse(isUserExistsByAuthId);
    }
}