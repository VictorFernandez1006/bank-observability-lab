package com.bank.observability.transfer.application.service;

import com.bank.observability.transfer.application.command.CreateTransferCommand;
import com.bank.observability.transfer.application.port.output.TransferIdGenerator;
import com.bank.observability.transfer.application.port.output.TransferRepository;
import com.bank.observability.transfer.domain.exception.IdempotencyConflictException;
import com.bank.observability.transfer.domain.model.Transfer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
public class CreateTransferServiceTest {

    private TransferRepository repository;
    private TransferIdGenerator idGenerator;
    private CreateTransferService service;

    private final AtomicInteger generateIds = new AtomicInteger();

    private static final String IDEMPOTENCY_KEY = "transfer-request-0001";

    @BeforeEach
    void setUp(){
        repository = new FakeTransferRepository();

        idGenerator = () -> "TRF-" + generateIds.incrementAndGet();

        Clock clock = Clock.fixed(Instant.parse("2026-12-03T15:00:00Z"), ZoneOffset.UTC);

        service = new CreateTransferService(repository, idGenerator, clock);
    }

    @Test
    void shouldCreateTransferSuccessfully(){
        var command = validCommand(IDEMPOTENCY_KEY);

        var result = service.execute(command);

        assertNotNull(result);
        assertEquals("TRF-1", result.transferId());
        assertEquals("PENDING", result.status());
        assertEquals(new BigDecimal("150.50"), result.amount());
        assertEquals("PEN", result.currency());
    }


    @Test
    void shouldReturnExistingTransferWhenRequestIsRepeated(){
        var command = validCommand(IDEMPOTENCY_KEY);

        var firstResult = service.execute(command);
        var secondResult = service.execute(command);

        assertEquals(firstResult.transferId(), secondResult.transferId());

        assertEquals(1, generateIds.get());
    }

    @Test
    void shouldRejectsSameIdempotencyKeyWithDifferentRequest(){
        var firstCommand = validCommand(IDEMPOTENCY_KEY);
        var secondCommand = new CreateTransferCommand(
                "ACC-10001",
                "ACC-20001",
                new BigDecimal("300.00"),
                "PEN",
                IDEMPOTENCY_KEY
        );

        service.execute(firstCommand);
        assertThrows(IdempotencyConflictException.class, () -> service.execute(secondCommand));
    }

    @Test
    void shouldRejectInvalidIdempotencyKey(){
        var command = validCommand("invalid");

        assertThrows(IllegalArgumentException.class, () -> service.execute(command));
    }


    private CreateTransferCommand validCommand(String key){
        return new CreateTransferCommand(
                "ACC-10001",
                "ACC-20001",
                new BigDecimal("150.50"),
                "PEN",
                key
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
