package com.bank.obsevability.transfer.application.port.input;

import com.bank.obsevability.transfer.application.command.CreateTransferCommand;
import com.bank.obsevability.transfer.application.result.TransferResult;

public interface CreateTransferUseCase {
    TransferResult execute(CreateTransferCommand command);
}
