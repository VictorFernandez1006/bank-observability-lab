package com.bank.observability.transfer.application.port.output;

import com.bank.observability.transfer.domain.model.Transfer;

import java.util.Optional;

public interface TransferRepository {

    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);
    Optional <Transfer> findByTransferId(String transferId);
    Transfer save(Transfer transfer, String idempotencyKey);
}
