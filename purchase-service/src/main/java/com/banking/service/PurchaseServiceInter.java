package com.banking.service;

import com.banking.dto.event.ResultEvent;
import com.banking.dto.request.PurchaseRequest;
import com.banking.dto.response.PurchaseResponse;

public interface PurchaseServiceInter {

    PurchaseResponse createPurchase(PurchaseRequest request);

    void purchaseOnFailed(ResultEvent event);

    void purchaseOnSuccess(ResultEvent event);
}
