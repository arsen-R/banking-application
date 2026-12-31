package com.arsen.customerservice.repository;

import com.arsen.customerservice.model.entity.IndividualCustomer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IndividualCustomerRepository extends JpaRepository<IndividualCustomer, String> {
    Optional<IndividualCustomer> findByEmail(String email);
    Optional<IndividualCustomer> findByAuthId(String authId);

    boolean existsByAuthId(String authId);
    boolean existsByEmail(String email);
}
