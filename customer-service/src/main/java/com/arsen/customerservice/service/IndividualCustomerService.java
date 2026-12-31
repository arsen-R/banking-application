package com.arsen.customerservice.service;

import com.arsen.customerservice.model.dto.IndividualCustomerDto;
import com.arsen.customerservice.model.request.ChangeCustomerStatusRequest;
import com.arsen.customerservice.model.request.CreateIndividualCustomerRequest;
import com.arsen.customerservice.model.request.IndividualCustomerUpdateRequest;
import com.arsen.customerservice.model.response.PageResponse;

public interface IndividualCustomerService {
    PageResponse<IndividualCustomerDto> findAllUsers(Integer page, Integer pageSize);
    IndividualCustomerDto findUserById(String userId);
    IndividualCustomerDto findUserByEmail(String email);
    IndividualCustomerDto createUser(CreateIndividualCustomerRequest createIndividualCustomerRequest);
    IndividualCustomerDto updateUserById(String userId, IndividualCustomerUpdateRequest individualCustomerUpdateRequest);
    void deleteUserById(String userId);
    IndividualCustomerDto changeUserStatus(String userId, ChangeCustomerStatusRequest changeCustomerStatusRequest);
}
