package com.arsen.userservice.controller;

import com.arsen.userservice.model.dto.UserDto;
import com.arsen.userservice.model.request.CreateUserRequest;
import com.arsen.userservice.model.response.PageResponse;
import com.arsen.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody CreateUserRequest createUserRequest) {
        var result = userService.createUser(createUserRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping
    public ResponseEntity<PageResponse<UserDto>> getAllUsers(@RequestParam(required = true, name = "page") Integer page,
                                                             @RequestParam(required = true, name = "pageSize") Integer pageSize) {
        var result = userService.findAllUsers(page, pageSize);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

}
