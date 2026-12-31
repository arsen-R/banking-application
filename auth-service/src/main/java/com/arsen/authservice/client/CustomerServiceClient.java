package com.arsen.authservice.client;

import com.arsen.authservice.model.dto.UserDto;
import com.arsen.authservice.model.request.CreateIndividualCustomerRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "customer-service", path = "/api/v1/customer")
public interface CustomerServiceClient {
    @PostMapping
    ResponseEntity<UserDto> createIndividualCustomer(@Valid @RequestBody CreateIndividualCustomerRequest createIndividualCustomerRequest);
}