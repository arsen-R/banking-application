package com.arsen.customerservice.service;

import com.arsen.customerservice.exception.CreateCustomerException;
import com.arsen.customerservice.exception.CustomerNotFoundException;
import com.arsen.customerservice.model.dto.IndividualCustomerDto;
import com.arsen.customerservice.model.entity.IndividualCustomer;
import com.arsen.customerservice.model.enums.CustomerStatus;
import com.arsen.customerservice.model.mapper.AddressMapper;
import com.arsen.customerservice.model.mapper.IndividualCustomerMapper;
import com.arsen.customerservice.model.request.ChangeCustomerStatusRequest;
import com.arsen.customerservice.model.request.CreateIndividualCustomerRequest;
import com.arsen.customerservice.model.request.IndividualCustomerUpdateRequest;
import com.arsen.customerservice.model.response.PageResponse;
import com.arsen.customerservice.repository.IndividualCustomerRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class IndividualCustomerServiceImpl implements IndividualCustomerService {
    private final IndividualCustomerRepository individualCustomerRepository;
    private final IndividualCustomerMapper individualCustomerMapper;
    private final AddressMapper addressMapper;

    public IndividualCustomerServiceImpl(IndividualCustomerRepository individualCustomerRepository,
                                         IndividualCustomerMapper individualCustomerMapper,
                                         AddressMapper addressMapper) {
        this.individualCustomerRepository = individualCustomerRepository;
        this.individualCustomerMapper = individualCustomerMapper;
        this.addressMapper = addressMapper;
    }

    @Override
    public PageResponse<IndividualCustomerDto> findAllUsers(Integer page, Integer pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize);
        Page<IndividualCustomer> userPages = individualCustomerRepository.findAll(pageable);
        List<IndividualCustomerDto> individualCustomerDtos = userPages.stream().map(individualCustomerMapper::userToUserDto).toList();
        return PageResponse.<IndividualCustomerDto>builder().content(individualCustomerDtos)
                .page(page)
                .pageSize(pageSize)
                .totalElements(userPages.getTotalElements())
                .totalPages(userPages.getTotalPages())
                .build();
    }

    @Override
    public IndividualCustomerDto findUserById(String userId) {
        return individualCustomerRepository.findById(userId).map(individualCustomerMapper::userToUserDto).orElseThrow(() ->
                new CustomerNotFoundException("User not found! Check your id is correct or not blank!"));
    }

    @Override
    public IndividualCustomerDto findUserByEmail(String email) {
        return individualCustomerRepository.findByEmail(email).map(individualCustomerMapper::userToUserDto).orElseThrow(() ->
                new CustomerNotFoundException("User not found!"));
    }

    @Override
    @Transactional
    public IndividualCustomerDto createUser(CreateIndividualCustomerRequest createIndividualCustomerRequest) {
        if (individualCustomerRepository.existsByAuthId(createIndividualCustomerRequest.authId())) {
            throw new CreateCustomerException("AuthId already exists!");
        }

        if (individualCustomerRepository.existsByEmail(createIndividualCustomerRequest.email())) {
            throw new CreateCustomerException("Email already exists!");
        }

        IndividualCustomer newIndividualCustomer = new IndividualCustomer(
                createIndividualCustomerRequest.authId(),
                createIndividualCustomerRequest.firstName(),
                createIndividualCustomerRequest.middleName(),
                createIndividualCustomerRequest.lastName(),
                createIndividualCustomerRequest.email(),
                createIndividualCustomerRequest.birthday(),
                createIndividualCustomerRequest.cellPhoneNumber(),
                CustomerStatus.ACTIVE,
                addressMapper.addressRequestToAddress(createIndividualCustomerRequest.address()),
                createIndividualCustomerRequest.citizenship(),
                createIndividualCustomerRequest.residencyStatus()
        );

        IndividualCustomer savedIndividualCustomer = individualCustomerRepository.saveAndFlush(newIndividualCustomer);
        return individualCustomerMapper.userToUserDto(savedIndividualCustomer);
    }

    @Override
    @Transactional
    public IndividualCustomerDto updateUserById(String userId, IndividualCustomerUpdateRequest individualCustomerUpdateRequest) {
        IndividualCustomer individualCustomer = individualCustomerRepository.findById(userId).orElseThrow(() -> new CustomerNotFoundException("User not found!"));

        individualCustomer.setFirstName(individualCustomerUpdateRequest.firstName());
        individualCustomer.setMiddleName(individualCustomerUpdateRequest.middleName());
        individualCustomer.setLastName(individualCustomerUpdateRequest.lastName());
        individualCustomer.setCellPhoneNumber(individualCustomerUpdateRequest.cellPhoneNumber());
        individualCustomer.setBirthday(individualCustomerUpdateRequest.birthday());
        individualCustomer.setUpdatedAt(Date.from(Instant.now()));
        individualCustomer.setCitizenship(individualCustomerUpdateRequest.citizenship());
        individualCustomer.setResidencyStatus(individualCustomerUpdateRequest.residencyStatus());
        addressMapper.updateAddress(individualCustomerUpdateRequest.address(), individualCustomer.getAddress());

        IndividualCustomer savedIndividualCustomer = individualCustomerRepository.saveAndFlush(individualCustomer);
        return individualCustomerMapper.userToUserDto(savedIndividualCustomer);
    }

    @Override
    @Transactional
    public void deleteUserById(String userId) {
        IndividualCustomer individualCustomer = individualCustomerRepository.findById(userId).orElseThrow(() -> new CustomerNotFoundException("User not found!"));
        individualCustomerRepository.delete(individualCustomer);
    }

    @Override
    @Transactional
    public IndividualCustomerDto changeUserStatus(String userId, ChangeCustomerStatusRequest changeCustomerStatusRequest) {
        IndividualCustomer individualCustomer = individualCustomerRepository.findById(userId).orElseThrow(() -> new CustomerNotFoundException("User not found!"));
        individualCustomer.setCustomerStatus(changeCustomerStatusRequest.customerStatus());
        IndividualCustomer savedIndividualCustomer = individualCustomerRepository.saveAndFlush(individualCustomer);
        return individualCustomerMapper.userToUserDto(savedIndividualCustomer);
    }
}
