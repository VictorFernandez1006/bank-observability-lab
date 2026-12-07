package com.bank.observability.transfer.application.port.input;

import com.bank.observability.transfer.application.result.TransferResult;

public interface GetTransferByIdUseCase {
    TransferResult execute(String transferId);
}
