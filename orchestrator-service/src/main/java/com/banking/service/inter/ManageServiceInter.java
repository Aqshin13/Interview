package com.banking.service.inter;

import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;

public interface ManageServiceInter {

    void handleTopUpCreate(Event event);
    void handlePurchaseCreate(Event event);
    void handleResultTopUp(ResultEvent event);
    void handleResultPurchase(ResultEvent event);
    void handleRefundCreate(Event event);
    void handleResultRefund(ResultEvent event);
}
