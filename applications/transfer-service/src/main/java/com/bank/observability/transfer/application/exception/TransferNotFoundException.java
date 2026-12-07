package com.bank.observability.transfer.application.exception;

public class TransferNotFoundException extends RuntimeException {
    public TransferNotFoundException(String transferId) {
        super("Transfer not found: " + transferId);
    }
}
