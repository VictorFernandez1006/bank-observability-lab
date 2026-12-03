package com.bank.observability.transfer.application.service;

import com.bank.observability.transfer.application.command.CreateTransferCommand;
import com.bank.observability.transfer.application.port.input.CreateTransferUseCase;
import com.bank.observability.transfer.application.port.output.TransferIdGenerator;
import com.bank.observability.transfer.application.port.output.TransferRepository;
import com.bank.observability.transfer.application.result.TransferResult;
import com.bank.observability.transfer.domain.exception.IdempotencyConflictException;
import com.bank.observability.transfer.domain.model.Transfer;
import com.bank.observability.transfer.domain.model.TransferStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Clock;
import java.util.Objects;

@ApplicationScoped
public class CreateTransferService implements CreateTransferUseCase {
    private final TransferRepository transferRepository;
    private final TransferIdGenerator transferIdGenerator;
    private final Clock clock;

    @Inject
    public CreateTransferService(TransferRepository transferRepository, TransferIdGenerator transferIdGenerator, Clock clock) {
        this.transferRepository = transferRepository;
        this.transferIdGenerator = transferIdGenerator;
        this.clock = clock;
    }

    @Override
    public TransferResult execute(CreateTransferCommand command) {
        validateCommand(command);

        var existingTransfer = transferRepository.findByIdempotencyKey(command.idempotencyKey());

        if (existingTransfer.isPresent()){
            var existing = existingTransfer.get();
            if (!matchesRequest(existing, command)){
                throw new IdempotencyConflictException(
                        "Idempotency key was already used with another request"
                );
            }

            return toResult(existing);
        }

        var transfer = new Transfer(
                transferIdGenerator.generate(),
                command.sourceAccountId(),
                command.destinationAccountId(),
                command.amount(),
                command.currency(),
                TransferStatus.PENDING,
                clock.instant()
        );

        var savedTransfer = transferRepository.save(transfer,  command.idempotencyKey());

        if (!savedTransfer.representsSameRequest(transfer)){
            throw new IdempotencyConflictException("Idempotency key was concurrently used with another request");
        }

        return toResult(savedTransfer);
    }

    private void validateCommand(CreateTransferCommand command){
        Objects.requireNonNull(command, "Command cannot be null");

        if (command.idempotencyKey() == null
        || command.idempotencyKey().isBlank()
        || command.idempotencyKey().length() < 16
        || command.idempotencyKey().length() > 128
        ){
            throw new IllegalArgumentException("Invalid idempotency key");
        }
    }

    private boolean matchesRequest(Transfer transfer, CreateTransferCommand command){
        return transfer.sourceAccountId().equals(command.sourceAccountId())
                && transfer.destinationAccountId().equals(command.destinationAccountId())
                && transfer.amount().compareTo(command.amount()) == 0
                && transfer.currency().equals(command.currency());
    }

    private TransferResult toResult(Transfer transfer){
        return new TransferResult(
                transfer.transferId(),
                transfer.status().name(),
                transfer.amount(),
                transfer.currency()
        );
    }
}
