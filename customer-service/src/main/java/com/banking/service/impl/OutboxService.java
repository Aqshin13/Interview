package com.banking.service.impl;


import com.banking.dao.InboxRepository;
import com.banking.dao.OutboxRepository;
import com.banking.entity.Inbox;
import com.banking.entity.Outbox;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OutboxService {


    private final OutboxRepository outboxRepository;
    private final InboxRepository inboxRepository;


    public void saveSuccess(Outbox outbox){
        outboxRepository.save(outbox);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveFailed(Outbox outbox){
        outboxRepository.save(outbox);
    }


}
