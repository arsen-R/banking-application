package com.arsen.userservice.service;

import com.arsen.userservice.exception.CreateUserException;
import com.arsen.userservice.exception.UserNotFoundException;
import com.arsen.userservice.model.dto.UserDto;
import com.arsen.userservice.model.entity.User;
import com.arsen.userservice.model.enums.UserStatus;
import com.arsen.userservice.model.mapper.AddressMapper;
import com.arsen.userservice.model.mapper.UserMapper;
import com.arsen.userservice.model.request.ChangeUserStatusRequest;
import com.arsen.userservice.model.request.CreateUserRequest;
import com.arsen.userservice.model.request.UserUpdateRequest;
import com.arsen.userservice.model.response.PageResponse;
import com.arsen.userservice.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AddressMapper addressMapper;

    public UserServiceImpl(UserRepository userRepository,
                           UserMapper userMapper,
                           AddressMapper addressMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.addressMapper = addressMapper;
    }

    @Override
    public PageResponse<UserDto> findAllUsers(Integer page, Integer pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize);
        Page<User> userPages = userRepository.findAll(pageable);
        List<UserDto> userDtos = userPages.stream().map(userMapper::userToUserDto).toList();
        return PageResponse.<UserDto>builder().content(userDtos)
                .page(page)
                .pageSize(pageSize)
                .totalElements(userPages.getTotalElements())
                .totalPages(userPages.getTotalPages())
                .build();
    }

    @Override
    public UserDto findUserById(String userId) {
        return userRepository.findById(userId).map(userMapper::userToUserDto).orElseThrow(() ->
                new UserNotFoundException("User not found! Check your id is correct or not blank!"));
    }

    @Override
    public UserDto findUserByEmail(String email) {
        return userRepository.findByEmail(email).map(userMapper::userToUserDto).orElseThrow(() ->
                new UserNotFoundException("User not found!"));
    }

    @Override
    @Transactional
    public UserDto createUser(CreateUserRequest createUserRequest) {
        if (userRepository.existsByAuthId(createUserRequest.authId())) {
            throw new CreateUserException("AuthId already exists!");
        }

        if (userRepository.existsByEmail(createUserRequest.email())) {
            throw new CreateUserException("Email already exists!");
        }

        User newUser = new User(
                createUserRequest.authId(),
                createUserRequest.firstName(),
                createUserRequest.middleName(),
                createUserRequest.lastName(),
                createUserRequest.email(),
                createUserRequest.birthday(),
                createUserRequest.cellPhoneNumber(),
                UserStatus.ACTIVE,
                addressMapper.addressRequestToAddress(createUserRequest.address()),
                createUserRequest.citizenship(),
                createUserRequest.residencyStatus()
        );

        User savedUser = userRepository.saveAndFlush(newUser);
        return userMapper.userToUserDto(savedUser);
    }

    @Override
    @Transactional
    public UserDto updateUserById(String userId, UserUpdateRequest userUpdateRequest) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found!"));

        user.setFirstName(userUpdateRequest.firstName());
        user.setMiddleName(userUpdateRequest.middleName());
        user.setLastName(userUpdateRequest.lastName());
        user.setCellPhoneNumber(userUpdateRequest.cellPhoneNumber());
        user.setBirthday(userUpdateRequest.birthday());
        user.setUpdatedAt(Date.from(Instant.now()));
        user.setCitizenship(userUpdateRequest.citizenship());
        user.setResidencyStatus(userUpdateRequest.residencyStatus());
        addressMapper.updateAddress(userUpdateRequest.address(), user.getAddress());

        User savedUser = userRepository.saveAndFlush(user);
        return userMapper.userToUserDto(savedUser);
    }

    @Override
    @Transactional
    public void deleteUserById(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found!"));
        userRepository.delete(user);
    }

    @Override
    @Transactional
    public UserDto changeUserStatus(String userId, ChangeUserStatusRequest changeUserStatusRequest) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found!"));
        user.setUserStatus(changeUserStatusRequest.userStatus());
        User savedUser = userRepository.saveAndFlush(user);
        return userMapper.userToUserDto(savedUser);
    }
}
