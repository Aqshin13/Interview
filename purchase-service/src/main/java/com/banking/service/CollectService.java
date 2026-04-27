package com.banking.service;


import com.banking.dao.TransactionRepository;
import com.banking.dto.response.TransactionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectService {

    private final TransactionRepository transactionRepository;


    public List<TransactionDTO> getAll(long customerId) {
        return transactionRepository.
                findAllByReceiverOrSender(customerId, customerId)
                .stream()
                .map(x -> new TransactionDTO(x.getId(), x.getType(),
                        x.getSender(),
                        x.getReceiver(),
                        x.getCreatedTime(),
                        x.getStatus(),
                        x.getAmount()
                )).toList();
    }
}
