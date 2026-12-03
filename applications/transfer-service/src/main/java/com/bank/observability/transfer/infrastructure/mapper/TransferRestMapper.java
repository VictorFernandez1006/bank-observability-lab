package com.bank.observability.transfer.infrastructure.mapper;

import com.bank.observability.transfer.infrastructure.adapter.input.generated.model.CreateTransferRequest;
import com.bank.observability.transfer.infrastructure.adapter.input.generated.model.TransferResponse;
import com.bank.observability.transfer.application.command.CreateTransferCommand;
import com.bank.observability.transfer.application.result.TransferResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;

@Mapper(componentModel = "cdi")
public interface TransferRestMapper {

    @Mapping(
            target = "amount",
            source = "request.amount",
            qualifiedByName = "toBigDecimal"
    )
    @Mapping(
            target = "currency",
            expression = "java(request.getCurrency() == null ? null : request.getCurrency().toString())"
    )
    @Mapping(
            target = "idempotencyKey",
            source = "idempotencyKey"
    )
    CreateTransferCommand toCommand(CreateTransferRequest request, String idempotencyKey);


    @Mapping(
            target = "amount",
            source = "amount",
            qualifiedByName = "toAmountString"
    )
    TransferResponse toResponse(TransferResult result);

    @Named("toBigDecimal")
    default BigDecimal toBigDecimal(String amount) {
        return amount == null ? null : new BigDecimal(amount);
    }

    @Named("toAmountString")
    default String toAmountString(BigDecimal amount){
        return amount == null ? null : amount.toPlainString();
    }
}
