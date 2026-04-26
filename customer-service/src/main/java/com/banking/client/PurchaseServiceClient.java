package com.banking.client;


import com.banking.client.dto.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class PurchaseServiceClient {

//    @Qualifier("topUpServiceClient")
//    private final RestClient topUpServiceClient;

    @Qualifier("purchaseClient")
    private final RestClient purchaseClient;

    public PurchaseServiceClient( RestClient purchaseClient) {
//        this.topUpServiceClient = topUpServiceClient;
        this.purchaseClient = purchaseClient;
    }


    public List<Transaction> getAllPurchaseAndRefunds(long id) {
        return purchaseClient.get()
                .uri("/api/v1/transaction/all/{id}",id)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Transaction>>() {});
    }
}
