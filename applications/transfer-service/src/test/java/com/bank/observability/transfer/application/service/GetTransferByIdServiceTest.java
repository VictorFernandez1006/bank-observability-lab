package com.bank.observability.transfer.application.service;

import com.bank.observability.transfer.application.exception.TransferNotFoundException;
import com.bank.observability.transfer.application.port.output.TransferRepository;
import com.bank.observability.transfer.application.result.TransferResult;
import com.bank.observability.transfer.domain.model.Transfer;
import com.bank.observability.transfer.domain.model.TransferStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GetTransferByIdServiceTest {
    private FakeTransferRepository transferRepository;
    private GetTransferByIdService getTransferByIdService;

    @BeforeEach
    void setUp(){
        transferRepository = new FakeTransferRepository();
        getTransferByIdService = new GetTransferByIdService(transferRepository);
    }

    @Test
    void shouldReturnTransferWhenTransferExists(){
        // Arrange
        Transfer transfer = createTransfer();
        transferRepository.save(transfer, "IDEMPOTENCY-KEY-001");

        // Act
        TransferResult result = getTransferByIdService.execute("TRF-001");

        // Assert
        assertNotNull(result);
        assertEquals("TRF-001", result.transferId());
        assertEquals("PENDING", result.status());
        assertEquals(new BigDecimal("150.00"), result.amount());
        assertEquals("PEN", result.currency());
    }

    @Test
    void shouldThrowTransferNotFoundExceptionWhenTransferDoesExist(){
        // Act & Assert
        TransferNotFoundException exception = assertThrows(
                TransferNotFoundException.class,
                () -> getTransferByIdService.execute("TRF-999")
        );

        assertEquals("Transfer not found: TRF-999", exception.getMessage());;
    }



    private Transfer createTransfer(){
        return new Transfer(
                "TRF-001",
                "ACC-001",
                "ACC-002",
                new BigDecimal("150.00"),
                "PEN",
                TransferStatus.PENDING,
                Instant.parse("2026-12-07T10:00:00Z")
        );
    }
    private static class FakeTransferRepository implements TransferRepository {

        private final HashMap<String, Transfer> transfers = new HashMap<>();

        @Override
        public Optional<Transfer> findByIdempotencyKey(String idempotencyKey) {
            return Optional.ofNullable(transfers.get(idempotencyKey));
        }

        @Override
        public Optional<Transfer> findByTransferId(String transferId) {
            return transfers.values()
                    .stream()
                    .filter(transfer -> transfer.transferId().equals(transferId))
                    .findFirst();
        }

        @Override
        public Transfer save(Transfer transfer, String idempotencyKey) {
            return transfers.computeIfAbsent(idempotencyKey, ignored -> transfer);
        }
    }

}