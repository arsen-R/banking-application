package com.arsen.customerservice.controller;

import com.arsen.customerservice.model.dto.IndividualCustomerDto;
import com.arsen.customerservice.model.request.CreateIndividualCustomerRequest;
import com.arsen.customerservice.model.response.PageResponse;
import com.arsen.customerservice.service.IndividualCustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customer")
public class CustomerController {
    private final IndividualCustomerService individualCustomerService;

    public CustomerController(IndividualCustomerService individualCustomerService) {
        this.individualCustomerService = individualCustomerService;
    }

    @PostMapping
    public ResponseEntity<IndividualCustomerDto> createIndividualCustomer(@Valid @RequestBody CreateIndividualCustomerRequest createIndividualCustomerRequest) {
        var result = individualCustomerService.createUser(createIndividualCustomerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping
    public ResponseEntity<PageResponse<IndividualCustomerDto>> getAllUsers(@RequestParam(required = true, name = "page") Integer page,
                                                                           @RequestParam(required = true, name = "pageSize") Integer pageSize) {
        var result = individualCustomerService.findAllUsers(page, pageSize);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

}
