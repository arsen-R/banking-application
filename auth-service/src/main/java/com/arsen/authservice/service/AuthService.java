package com.arsen.authservice.service;

import com.arsen.authservice.model.request.RegisterIndividualCustomerRequest;
import com.arsen.authservice.model.response.JwtResponse;

public interface AuthService {
    JwtResponse registerIndividualCustomer(RegisterIndividualCustomerRequest registerIndividualCustomerRequest);
}
