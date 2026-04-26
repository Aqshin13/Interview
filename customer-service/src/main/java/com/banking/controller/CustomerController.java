package com.banking.controller;


import com.banking.dto.request.CustomerSaveRequest;
import com.banking.dto.response.BalanceResponse;
import com.banking.dto.response.CustomerHistory;
import com.banking.dto.response.CustomerResponse;
import com.banking.entity.Customer;
import com.banking.service.impl.CustomerServiceImpl;
import com.banking.service.inter.CustomerServiceInter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {


    private final CustomerServiceInter customerServiceInter;

    @PostMapping("/add")
    public ResponseEntity<CustomerResponse> save(@Valid @RequestBody CustomerSaveRequest request) {
        CustomerResponse customerResponse = customerServiceInter.save(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(customerResponse);
    }


    @GetMapping("/{id}")
    public ResponseEntity<CustomerHistory> getInfo(@PathVariable Long id,
                                                      @RequestHeader("customer-id") String customerId
                                                      ) {

        long customer=Long.parseLong(customerId);
        if (customer!=id){
            return ResponseEntity.status(401).build();
        }
        CustomerHistory info
                = customerServiceInter.getCustomer(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(info);
    }

    @GetMapping("/gsm/{gsm}")
    public ResponseEntity<?> checkCustomer(@PathVariable String gsm){
       Customer customer= customerServiceInter.findByGSM(gsm);
       if (customer==null){
           return ResponseEntity.ok(Optional.empty());
       }
       return ResponseEntity.ok(customer);

    }

}
