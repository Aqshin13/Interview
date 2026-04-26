package com.banking.client;


import com.banking.client.dto.Transaction;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class TopupServiceClient {


    @Qualifier("topUpClient")
    private final RestClient topUpClient;

    public TopupServiceClient(RestClient topUpClient) {
        this.topUpClient = topUpClient;
    }

    public List<Transaction> getAllTopUp(long id) {
        return topUpClient.get()
                .uri("/api/v1/transfer/all/{id}",id)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Transaction>>() {});
    }

















}
