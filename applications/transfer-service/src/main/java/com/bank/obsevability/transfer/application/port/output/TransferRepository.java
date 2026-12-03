package com.bank.obsevability.transfer.application.port.output;

import com.bank.obsevability.transfer.domain.model.Transfer;

import java.util.Optional;

public interface TransferRepository {

    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);
    Transfer save(Transfer transfer, String idempotencyKey);
}
