package com.banking.controller;


import com.banking.dto.request.TopupRequest;
import com.banking.dto.request.TransferRequest;
import com.banking.dto.response.TransactionDTO;
import com.banking.service.impl.TransferServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transfer")
@RequiredArgsConstructor
public class MoneyTransferController {


    private final TransferServiceImpl service;

    @PostMapping
    public ResponseEntity<?> sendMoney(
            @RequestHeader("customer-id") String senderId,
            @RequestBody @Valid TopupRequest request) {

        long sender = Long.parseLong(senderId);
        service.createTopUpRequest(new TransferRequest(
                request.amount(), sender, request.receiver()
        ));
        return ResponseEntity.ok().body("Transfer is being processing");
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<List<TransactionDTO>> getAll(@PathVariable Long id) {

        List<TransactionDTO> transactionDTOS = service.getAll(id);

        if (transactionDTOS.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        return ResponseEntity.ok(transactionDTOS);
    }


}
