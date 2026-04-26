package com.banking.dao;

import com.banking.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction,Long> {


    @Query("select t from Transaction t where" +
            "  t.type=com.banking.entity.Transaction.TransactionType.PURCHASE and  t.status=com.banking.entity.Transaction.TransactionStatus.SUCCESS and t.isRefund=false and  t.id=:id")
    Optional<Transaction> getTransaction(Long id);


    List<Transaction> findAllByReceiverOrSender(Long receiver, Long sender);

}
