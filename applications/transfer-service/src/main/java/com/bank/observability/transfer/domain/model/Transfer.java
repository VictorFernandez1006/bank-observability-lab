package com.bank.observability.transfer.domain.model;

import com.bank.observability.transfer.domain.exception.InvalidTransferException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;

public record Transfer (
        String transferId,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        String currency,
        TransferStatus status,
        Instant createAt
){
    private static final Set<String> SUPPORTED_CURRENCIES = Set.of("PEN", "USD");

    public Transfer {
        Objects.requireNonNull(transferId);
        Objects.requireNonNull(sourceAccountId);
        Objects.requireNonNull(destinationAccountId);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(currency);
        Objects.requireNonNull(status);
        Objects.requireNonNull(createAt);

        if (sourceAccountId.isBlank() || destinationAccountId.isBlank()){
            throw new InvalidTransferException("Account identifiers cannot be blank");
        }

        if (sourceAccountId.equals(destinationAccountId)){
            throw new InvalidTransferException("Source and destination accounts must be different");
        }
        if (amount.signum() <= 0) {
            throw new InvalidTransferException(
                    "Transfer amount must be greater than zero"
            );
        }

        if (amount.scale() != 2) {
            throw new InvalidTransferException(
                    "Transfer amount must have exactly two decimal places"
            );
        }

        if (!SUPPORTED_CURRENCIES.contains(currency)){
            throw new InvalidTransferException("Unsupported currency: " + currency);
        }

    }

    public boolean representsSameRequest(Transfer other){
        return sourceAccountId.equals(other.sourceAccountId)
                && destinationAccountId.equals(other.destinationAccountId)
                && amount.compareTo(other.amount) == 0
                && currency.equals(other.currency);
    }
}
