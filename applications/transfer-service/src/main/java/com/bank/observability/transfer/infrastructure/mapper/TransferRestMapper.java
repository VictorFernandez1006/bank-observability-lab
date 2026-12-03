package com.bank.observability.transfer.infrastructure.mapper;

import com.bank.observability.transfer.infrastructure.adapter.input.generated.model.CreateTransferRequest;
import com.bank.observability.transfer.infrastructure.adapter.input.generated.model.TransferResponse;
import com.bank.observability.transfer.application.command.CreateTransferCommand;
import com.bank.observability.transfer.application.result.TransferResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;

@Mapper(
        componentModel = "cdi",
        imports = BigDecimal.class
)
public interface TransferRestMapper {

    @Mapping(target = "sourceAccountId", source = "request.sourceAccountId")
    @Mapping(target = "destinationAccountId", source = "request.destinationAccountId")
    @Mapping(
            target = "amount",
            expression = "java(new BigDecimal(request.getAmount()))"
    )
    @Mapping(
            target = "currency",
            expression = "java(request.getCurrency().value())"
    )
    @Mapping(target = "idempotencyKey", source = "idempotencyKey")
    CreateTransferCommand toCommand(
            CreateTransferRequest request,
            String idempotencyKey
    );

    @Mapping(target = "transferId", source = "result.transferId")
    @Mapping(
            target = "status",
            expression = "java(TransferResponse.StatusEnum.fromValue(result.status()))"
    )
    @Mapping(
            target = "amount",
            expression = "java(result.amount().toPlainString())"
    )
    @Mapping(
            target = "currency",
            expression = "java(TransferResponse.CurrencyEnum.fromValue(result.currency()))"
    )
    TransferResponse toResponse(TransferResult result);
}