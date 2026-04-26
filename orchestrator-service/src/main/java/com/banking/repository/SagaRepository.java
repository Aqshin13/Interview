package com.banking.repository;

import com.banking.entity.SagaState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SagaRepository extends JpaRepository<SagaState, UUID> {
    Optional<SagaState> findByBusinessIdAndSagaType(
            String businessId,
            SagaState.SagaType sagaType
    );
    List<SagaState> findByStatusInAndSagaType(
            List<SagaState.SagaStatus> statuses,
            SagaState.SagaType sagaType
    );


    List<SagaState> findByStatusIn(List<SagaState.SagaStatus> statuses);

}
