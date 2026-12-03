package com.bank.observability.transfer.application.port.input;

import com.bank.observability.transfer.application.command.CreateTransferCommand;
import com.bank.observability.transfer.application.result.TransferResult;

public interface CreateTransferUseCase {
    TransferResult execute(CreateTransferCommand command);
}
