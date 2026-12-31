package com.arsen.customerservice.model.mapper;

import com.arsen.customerservice.model.dto.IndividualCustomerDto;
import com.arsen.customerservice.model.entity.IndividualCustomer;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", uses = {AddressMapper.class})
public interface IndividualCustomerMapper {
    IndividualCustomerMapper INSTANCE = Mappers.getMapper(IndividualCustomerMapper.class);

    IndividualCustomerDto userToUserDto(IndividualCustomer individualCustomer);

    IndividualCustomer userDtoToUser(IndividualCustomerDto individualCustomerDto);
}
