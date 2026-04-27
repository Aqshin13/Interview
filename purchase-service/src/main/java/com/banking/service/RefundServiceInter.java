package com.banking.service;

import com.banking.dto.event.ResultEvent;

public interface RefundServiceInter {

    void createRefund(Long id,String senderId);

    void refundOnSuccess(ResultEvent event);

    void refundOnFailed(ResultEvent event);
}
