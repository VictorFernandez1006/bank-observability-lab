package com.bank.observability.transfer.application.command;

import java.math.BigDecimal;

public record CreateTransferCommand(
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        String currency,
        String idempotencyKey
) {
}
