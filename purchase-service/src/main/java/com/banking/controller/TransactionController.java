package com.banking.controller;


import com.banking.dto.request.PurchaseRequest;
import com.banking.dto.request.TransferRequest;
import com.banking.dto.response.PurchaseResponse;
import com.banking.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transaction")
@RequiredArgsConstructor
public class TransactionController {


    private final TransactionService service;

    @PostMapping("/purchase")
    public ResponseEntity<?> purchase(
            @RequestHeader("customer-id") String senderId,
            @Valid @RequestBody TransferRequest request) {
        long sender = Long.parseLong(senderId);
        PurchaseResponse response = service.createPurchase(
                new PurchaseRequest(request.amount(), sender, request.receiver())
        );
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<?> getAllCustomerTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(service.getAll(id));
    }

    @PostMapping("/purchase/{id}/refund")
    public ResponseEntity<?> refund(
            @RequestHeader("customer-id") String senderId,
            @PathVariable Long id) {


        service.createRefund(id,senderId);

        return ResponseEntity.ok().body("Operation is being process");
    }


}
