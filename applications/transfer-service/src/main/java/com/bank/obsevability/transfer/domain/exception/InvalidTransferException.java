package com.bank.obsevability.transfer.domain.exception;

public class InvalidTransferException extends RuntimeException{
    public InvalidTransferException(String message) {
        super(message);
    }
}
