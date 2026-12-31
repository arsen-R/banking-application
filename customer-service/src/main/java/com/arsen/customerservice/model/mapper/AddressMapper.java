package com.arsen.customerservice.model.mapper;

import com.arsen.customerservice.model.dto.AddressDto;
import com.arsen.customerservice.model.entity.Address;
import com.arsenr.model.request.AddressRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    AddressMapper INSTANCE = Mappers.getMapper(AddressMapper.class);

    AddressDto addressToAddressDto(Address address);
    Address addressDtoToAddress(AddressDto addressDto);

    AddressRequest addressToAddressRequest(Address address);
    Address addressRequestToAddress(AddressRequest addressRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateAddress(AddressRequest addressRequest, @MappingTarget Address address);
}
