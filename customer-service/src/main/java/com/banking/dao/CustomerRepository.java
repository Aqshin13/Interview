package com.banking.dao;

import com.banking.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer,Long> {


    Optional<Customer> findByGsmNumber(String gsmNumber);




}
