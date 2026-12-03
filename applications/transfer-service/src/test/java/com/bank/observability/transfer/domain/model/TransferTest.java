package com.bank.observability.transfer.domain.model;

import com.bank.observability.transfer.domain.exception.InvalidTransferException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TransferTest {

    @Test
    void shouldCreateValidTransfer(){
        var transfer = new Transfer(
                "TRF-001",
                "ACC-10001",
                "ACC-20001",
                new BigDecimal("150.50"),
                "PEN",
                TransferStatus.PENDING,
                Instant.now()
        );

        assertEquals("TRF-001", transfer.transferId());
        assertEquals(TransferStatus.PENDING, transfer.status());
    }

    @Test
    void shouldRejectSameSourceAndDestinationAccount() {
        assertThrows(
                InvalidTransferException.class,
                () -> new Transfer(
                        "TRF-001",
                        "ACC-10001",
                        "ACC-10001",
                        new BigDecimal("150.50"),
                        "PEN",
                        TransferStatus.PENDING,
                        Instant.now()
                )
        );
    }

    @Test
    void shouldRejectZeroAmount(){
        assertThrows(
                InvalidTransferException.class,
                () -> new Transfer(
                        "TRF-001",
                        "ACC-10001",
                        "ACC-20001",
                        new BigDecimal("0.00"),
                        "PEN",
                        TransferStatus.PENDING,
                        Instant.now()
                )
        );
    }

    @Test
    void shouldRejectUnsupportedCurrency() {
        assertThrows(InvalidTransferException.class,
                () -> new Transfer(
                        "TRF-001",
                        "ACC-10001",
                        "ACC-20001",
                        new BigDecimal("150.50"),
                        "EUR",
                        TransferStatus.PENDING,
                        Instant.now()
                )
        );
    }
}