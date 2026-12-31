package com.arsen.customerservice.model.request;

import com.arsen.customerservice.model.enums.CustomerStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeCustomerStatusRequest(
        @NotNull
        CustomerStatus customerStatus
) {
}
