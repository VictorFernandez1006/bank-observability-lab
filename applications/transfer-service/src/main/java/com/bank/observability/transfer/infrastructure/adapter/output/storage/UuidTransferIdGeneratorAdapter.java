package com.bank.observability.transfer.infrastructure.adapter.output.storage;

import com.bank.observability.transfer.application.port.output.TransferIdGenerator;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.UUID;

@ApplicationScoped
public class UuidTransferIdGeneratorAdapter implements TransferIdGenerator {
    @Override
    public String generate() {
        return "TRF-" + UUID.randomUUID();
    }
}
