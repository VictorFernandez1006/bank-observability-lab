package com.bank.observability.transfer.application.result;

import java.math.BigDecimal;

public record TransferResult (
        String transferId,
        String status,
        BigDecimal amount,
        String currency
) {
}
