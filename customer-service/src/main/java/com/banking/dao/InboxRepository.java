package com.banking.dao;

import com.banking.entity.Inbox;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxRepository extends JpaRepository<Inbox,Long> {


    boolean existsByMessageId(String messageId);
}
