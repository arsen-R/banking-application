package com.arsen.userservice.model.dto;

import com.arsen.userservice.model.enums.RoleName;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public record RoleDto(
        @Enumerated(EnumType.STRING)
        RoleName roleName
) {
}
