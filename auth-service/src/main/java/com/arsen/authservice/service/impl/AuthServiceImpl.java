package com.arsen.authservice.service.impl;

import com.arsen.authservice.client.CustomerServiceClient;
import com.arsen.authservice.exception.RegisterUserException;
import com.arsen.authservice.model.entity.Role;
import com.arsen.authservice.model.entity.User;
import com.arsen.authservice.model.enums.RoleName;
import com.arsen.authservice.model.enums.UserStatus;
import com.arsen.authservice.model.request.CreateIndividualCustomerRequest;
import com.arsen.authservice.model.request.RegisterIndividualCustomerRequest;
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

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerServiceClient customerServiceClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           CustomerServiceClient customerServiceClient,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.customerServiceClient = customerServiceClient;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public JwtResponse registerIndividualCustomer(RegisterIndividualCustomerRequest registerIndividualCustomerRequest) {
        if (userRepository.existsByEmail(registerIndividualCustomerRequest.email())) {
            throw new RegisterUserException("User with email %s already exists!".formatted(registerIndividualCustomerRequest.email()));
        }
        if (userRepository.existsByUsername(registerIndividualCustomerRequest.username())) {
            throw new RegisterUserException("User with username %s already exists!".formatted(registerIndividualCustomerRequest.username()));
        }

        Role role = roleRepository.findByRoleName(RoleName.CUSTOMER).orElseThrow(() -> new IllegalStateException("Role CUSTOMER is missing in auth-service"));

        User user = new User();
        user.setUsername(registerIndividualCustomerRequest.username());
        user.setEmail(registerIndividualCustomerRequest.email());
        user.setPassword(passwordEncoder.encode(registerIndividualCustomerRequest.password()));
        user.setUserStatus(UserStatus.ACTIVE);
        user.setRoles(new HashSet<>(Set.of(role)));

        User savedUser = userRepository.saveAndFlush(user);

        customerServiceClient.createIndividualCustomer(new CreateIndividualCustomerRequest(
                user.getId(),
                registerIndividualCustomerRequest.firstName(),
                registerIndividualCustomerRequest.middleName(),
                registerIndividualCustomerRequest.lastName(),
                user.getEmail(),
                registerIndividualCustomerRequest.birthday(),
                registerIndividualCustomerRequest.cellPhoneNumber(),
                registerIndividualCustomerRequest.address(),
                registerIndividualCustomerRequest.citizenship(),
                registerIndividualCustomerRequest.residencyStatus()
        ));

        String accessToken = jwtService.generateToken(new CustomUserDetail(savedUser));
        return JwtResponse.builder()
                .accessToken(accessToken)
                .expiresIn(jwtService.getExpirationMillis(accessToken))
                .tokenType("Bearer")
                .build();
    }
}
