package com.arsen.authservice.service.impl;

import com.arsen.authservice.client.UserServiceClient;
import com.arsen.authservice.exception.RegisterUserException;
import com.arsen.authservice.model.entity.Role;
import com.arsen.authservice.model.entity.User;
import com.arsen.authservice.model.enums.RoleName;
import com.arsen.authservice.model.enums.UserStatus;
import com.arsen.authservice.model.mapper.RoleMapper;
import com.arsen.authservice.model.request.CreateUserRequest;
import com.arsen.authservice.model.request.RegisterUserRequest;
import com.arsen.authservice.model.response.JwtResponse;
import com.arsen.authservice.repository.RoleRepository;
import com.arsen.authservice.repository.UserRepository;
import com.arsen.authservice.service.AuthService;
import com.arsen.authservice.service.JwtService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserServiceClient userServiceClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           UserServiceClient userServiceClient,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userServiceClient = userServiceClient;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public JwtResponse registerUser(RegisterUserRequest registerUserRequest) {
        if (userRepository.existsByEmail(registerUserRequest.email())) {
            throw new RegisterUserException("User with email %s already exists!".formatted(registerUserRequest.email()));
        }
        if (userRepository.existsByUsername(registerUserRequest.username())) {
            throw new RegisterUserException("User with username %s already exists!".formatted(registerUserRequest.username()));
        }

        Role role = roleRepository.findByRoleName(RoleName.CUSTOMER).orElseThrow(() -> new IllegalStateException("Role CUSTOMER is missing in auth-service"));

        User user = new User();
        user.setUsername(registerUserRequest.username());
        user.setEmail(registerUserRequest.email());
        user.setPassword(passwordEncoder.encode(registerUserRequest.password()));
        user.setUserStatus(UserStatus.ACTIVE);
        user.setRoles(new HashSet<>(Set.of(role)));

        User savedUser = userRepository.saveAndFlush(user);

        userServiceClient.createUser(new CreateUserRequest(
                user.getId(),
                registerUserRequest.firstName(),
                registerUserRequest.middleName(),
                registerUserRequest.lastName(),
                user.getEmail(),
                registerUserRequest.birthday(),
                registerUserRequest.cellPhoneNumber(),
                registerUserRequest.address(),
                registerUserRequest.citizenship(),
                registerUserRequest.residencyStatus()
        ));

        String accessToken = jwtService.generateToken(new CustomUserDetail(savedUser));
        return JwtResponse.builder()
                .accessToken(accessToken)
                .expiresIn(jwtService.getExpirationMillis(accessToken))
                .tokenType("Bearer")
                .build();
    }
}
