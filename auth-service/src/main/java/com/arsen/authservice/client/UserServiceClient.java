package com.arsen.authservice.client;

import com.arsen.authservice.model.dto.UserDto;
import com.arsen.authservice.model.request.CreateUserRequest;
import com.arsen.authservice.model.request.RegisterUserRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "user-service", path = "/api/v1/user")
public interface UserServiceClient {
    @PostMapping
    ResponseEntity<UserDto> createUser(@Valid @RequestBody CreateUserRequest createUserRequest);
}