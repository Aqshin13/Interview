package com.banking.service.inter;

import com.banking.dto.event.Event;

public interface TransferServiceInter {


    void  processTransfer(Event event);

    void processPurchase(Event event);

    void processRefund(Event event);
}
