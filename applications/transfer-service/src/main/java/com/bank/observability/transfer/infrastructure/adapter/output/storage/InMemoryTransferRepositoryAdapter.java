package com.bank.observability.transfer.infrastructure.adapter.output.storage;

import com.bank.observability.transfer.application.port.output.TransferRepository;
import com.bank.observability.transfer.domain.model.Transfer;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class InMemoryTransferRepositoryAdapter implements TransferRepository {

    private final ConcurrentHashMap<String, Transfer> transfers = new ConcurrentHashMap<>();

    @Override
    public Optional<Transfer> findByIdempotencyKey(String idempotencyKey) {
        return Optional.ofNullable(transfers.get(idempotencyKey));
    }

    @Override
    public Optional<Transfer> findByTransferId(String transferId) {
        return transfers.values()
                .stream()
                .filter(transfer -> transfer.transferId().equals(transferId))
                .findFirst();
    }

    @Override
    public Transfer save(Transfer transfer, String idempotencyKey) {
        return transfers.putIfAbsent(idempotencyKey, transfer) == null
                ? transfer
                : transfers.get(idempotencyKey);
    }
}
