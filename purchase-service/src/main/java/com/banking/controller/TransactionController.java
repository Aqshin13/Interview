package com.banking.controller;


import com.banking.dto.request.PurchaseRequest;
import com.banking.dto.request.TransferRequest;
import com.banking.dto.response.PurchaseResponse;
import com.banking.service.CollectService;
import com.banking.service.PurchaseServiceInter;
import com.banking.service.RefundServiceInter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transaction")
@RequiredArgsConstructor
public class TransactionController {


    private final PurchaseServiceInter service;
    private final RefundServiceInter refundServiceInter;
    private final CollectService collectService;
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
        return ResponseEntity.ok(collectService.getAll(id));
    }

    @PostMapping("/purchase/{id}/refund")
    public ResponseEntity<?> refund(
            @RequestHeader("customer-id") String senderId,
            @PathVariable Long id) {

        refundServiceInter.createRefund(id,senderId);

        return ResponseEntity.ok().body("Operation is being process");
    }


}
