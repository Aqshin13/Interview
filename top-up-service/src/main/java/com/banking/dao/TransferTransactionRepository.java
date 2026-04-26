package com.banking.dao;

import com.banking.entity.TransferTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferTransactionRepository
        extends JpaRepository<TransferTransaction,Long> {


    List<TransferTransaction> findAllByReceiverOrSender(Long receiver, Long sender);




}
