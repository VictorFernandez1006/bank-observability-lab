package com.bank.observability.transfer.application.service;

import com.bank.observability.transfer.application.exception.TransferNotFoundException;
import com.bank.observability.transfer.application.port.input.GetTransferByIdUseCase;
import com.bank.observability.transfer.application.port.output.TransferRepository;
import com.bank.observability.transfer.application.result.TransferResult;
import com.bank.observability.transfer.domain.model.Transfer;
import jakarta.inject.Inject;

public class GetTransferByIdService implements GetTransferByIdUseCase {

    private final TransferRepository transferRepository;

    @Inject
    public GetTransferByIdService(TransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @Override
    public TransferResult execute(String transferId) {
        Transfer transfer = transferRepository.findByTransferId(transferId)
                .orElseThrow(() -> new TransferNotFoundException(transferId));

        return  new TransferResult(
                transfer.transferId(),
                transfer.status().name(),
                transfer.amount(),
                transfer.currency()
        );
    }
}
