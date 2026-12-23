package com.stockflow.integration;

import com.stockflow.config.TestcontainersConfiguration;
import com.stockflow.dto.MovementRequest;
import com.stockflow.dto.MovementResponse;
import com.stockflow.event.LowStockEvent;
import com.stockflow.model.MovementType;
import com.stockflow.service.StockMovementService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Import({
        TestcontainersConfiguration.class,
        StockMovementIntegrationTest.RollbackTestConfiguration.class
})
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "stockflow.demo-data=false",
        "stockflow.admin.username=testadmin",
        "stockflow.admin.password=TestAdmin2026!",
        "stockflow.admin.full-name=Test Administrator",
        "stockflow.operator.password=",
        "stockflow.push.public-key=",
        "stockflow.push.private-key=",
        "stockflow.push.subject="
})
class StockMovementIntegrationTest {

    @Autowired
    private StockMovementService stockMovementService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RollbackProbe rollbackProbe;

    private record MovementAttempt(
            MovementResponse response,
            ResponseStatusException error) {
    }

    private Long productId;
    private Long departmentId;

    @BeforeEach
    void setUp() {

        String databaseName = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class);

        assertEquals("stockflow_test", databaseName);

        String uniqueId = UUID.randomUUID().toString();

        Long categoryId = jdbcTemplate.queryForObject(
                """
                        INSERT INTO categories (name)
                        VALUES (?)
                        RETURNING id
                        """,
                Long.class,
                "Categoria " + uniqueId);

        departmentId = jdbcTemplate.queryForObject(
                """
                        INSERT INTO departments (name)
                        VALUES (?)
                        RETURNING id
                        """,
                Long.class,
                "Departamento " + uniqueId);

        productId = jdbcTemplate.queryForObject(
                """
                        INSERT INTO products (
                            sku,
                            name,
                            stock,
                            min_stock,
                            category_id,
                            active,
                            version
                        )
                        VALUES (?, ?, ?, ?, ?, true, 0)
                        RETURNING id
                        """,
                Long.class,
                uniqueId,
                "Producto de prueba",
                10,
                2,
                categoryId);
    }

    @Test
    void shouldIncreaseStockWhenEntryIsRegistered() {

        MovementRequest request = createRequest(
                UUID.randomUUID(),
                MovementType.IN,
                5,
                null);

        MovementResponse response = stockMovementService.create(request, "testadmin");

        assertEquals(10, response.previousStock());
        assertEquals(15, response.resultingStock());
        assertEquals("testadmin", response.registeredBy());

        assertEquals(15, getCurrentStock());
        assertEquals(1L, countMovements());
    }

    @Test
    void shouldDecreaseStockWhenExitIsRegistered() {

        MovementRequest request = createRequest(
                UUID.randomUUID(),
                MovementType.OUT,
                4,
                departmentId);

        MovementResponse response = stockMovementService.create(request, "testadmin");

        assertEquals(10, response.previousStock());
        assertEquals(6, response.resultingStock());
        assertEquals(departmentId, response.departmentId());

        assertEquals(6, getCurrentStock());
        assertEquals(1L, countMovements());
    }

    @Test
    void shouldRejectExitWhenStockIsInsufficient() {

        MovementRequest request = createRequest(
                UUID.randomUUID(),
                MovementType.OUT,
                15,
                departmentId);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> stockMovementService.create(
                        request, "testadmin"));

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode());

        assertEquals(10, getCurrentStock());
        assertEquals(0L, countMovements());
    }

    @Test
    void shouldNotDuplicateMovementWhenOperationIsRepeated() {

        UUID operationUuid = UUID.randomUUID();

        MovementRequest request = createRequest(
                operationUuid,
                MovementType.IN,
                5,
                null);

        MovementResponse firstResponse = stockMovementService.create(request, "testadmin");

        MovementResponse secondResponse = stockMovementService.create(request, "testadmin");

        assertEquals(firstResponse.id(), secondResponse.id());
        assertEquals(operationUuid, secondResponse.operationUuid());

        assertEquals(15, getCurrentStock());
        assertEquals(1L, countMovements());
    }

    @Test
    void shouldRejectRepeatedUuidWithDifferentQuantity() {

        UUID operationUuid = UUID.randomUUID();

        MovementRequest originalRequest = createRequest(
                operationUuid,
                MovementType.IN,
                5,
                null);

        MovementRequest modifiedRequest = createRequest(
                operationUuid,
                MovementType.IN,
                8,
                null);

        stockMovementService.create(
                originalRequest, "testadmin");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> stockMovementService.create(
                        modifiedRequest, "testadmin"));

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode());

        assertEquals(15, getCurrentStock());
        assertEquals(1L, countMovements());
    }

    @Test
    void shouldRejectExitWithoutDepartment() {

        MovementRequest request = createRequest(
                UUID.randomUUID(),
                MovementType.OUT,
                3,
                null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> stockMovementService.create(
                        request, "testadmin"));

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals(10, getCurrentStock());
        assertEquals(0L, countMovements());
    }

    @Test
    void shouldRollbackStockAndMovementWhenUnexpectedErrorOccurs() {

        MovementRequest request = createRequest(
                UUID.randomUUID(),
                MovementType.OUT,
                8,
                departmentId);

        rollbackProbe.targetProductId = productId;

        try {

            assertThrows(
                    ForcedRollbackException.class,
                    () -> stockMovementService.create(
                            request, "testadmin"));

            // Estado dentro de la transaccion, antes del fallo.
            assertEquals(2, rollbackProbe.stockBeforeFailure);
            assertEquals(1L, rollbackProbe.movementsBeforeFailure);

            // Estado definitivo despues del rollback.
            assertEquals(10, getCurrentStock());
            assertEquals(0L, countMovements());

        } finally {
            rollbackProbe.targetProductId = null;
        }
    }

    @Test
    void shouldPreventNegativeStockDuringConcurrentExits()
            throws Exception {

        MovementRequest firstRequest = createRequest(
                UUID.randomUUID(),
                MovementType.OUT,
                8,
                departmentId);

        MovementRequest secondRequest = createRequest(
                UUID.randomUUID(),
                MovementType.OUT,
                8,
                departmentId);

        List<MovementAttempt> results = runConcurrently(
                firstRequest,
                secondRequest);

        long successfulOperations = results.stream()
                .filter(result -> result.response() != null)
                .count();

        long rejectedOperations = results.stream()
                .filter(result -> result.error() != null)
                .filter(result -> result.error().getStatusCode()
                        .equals(HttpStatus.CONFLICT))
                .filter(result -> "Existencias insuficientes"
                        .equals(result.error().getReason()))
                .count();

        assertEquals(1L, successfulOperations);
        assertEquals(1L, rejectedOperations);

        assertEquals(2, getCurrentStock());
        assertEquals(1L, countMovements());
    }

    @Test
    void shouldPreventDuplicateMovementsDuringConcurrentRetries()
            throws Exception {

        UUID operationUuid = UUID.randomUUID();

        MovementRequest request = createRequest(
                operationUuid,
                MovementType.IN,
                5,
                null);

        List<MovementAttempt> results = runConcurrently(
                request,
                request);

        MovementAttempt first = results.get(0);
        MovementAttempt second = results.get(1);

        assertNull(first.error());
        assertNull(second.error());

        assertNotNull(first.response());
        assertNotNull(second.response());

        assertEquals(
                first.response().id(),
                second.response().id());

        assertEquals(
                operationUuid,
                first.response().operationUuid());

        assertEquals(
                operationUuid,
                second.response().operationUuid());

        assertEquals(15, getCurrentStock());
        assertEquals(1L, countMovements());
    }

    private List<MovementAttempt> runConcurrently(
            MovementRequest firstRequest,
            MovementRequest secondRequest) throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch readyLatch = new CountDownLatch(2);

        CountDownLatch startLatch = new CountDownLatch(1);

        try {

            Future<MovementAttempt> firstFuture = executor.submit(() -> executeMovement(
                    firstRequest,
                    readyLatch,
                    startLatch));

            Future<MovementAttempt> secondFuture = executor.submit(() -> executeMovement(
                    secondRequest,
                    readyLatch,
                    startLatch));

            assertTrue(
                    readyLatch.await(10, TimeUnit.SECONDS),
                    "Los hilos no estuvieron listos a tiempo");

            startLatch.countDown();

            return List.of(
                    firstFuture.get(30, TimeUnit.SECONDS),
                    secondFuture.get(30, TimeUnit.SECONDS));

        } finally {

            startLatch.countDown();
            executor.shutdownNow();
        }
    }

    private MovementRequest createRequest(
            UUID operationUuid,
            MovementType type,
            int quantity,
            Long departmentId) {

        return new MovementRequest(
                operationUuid,
                productId,
                departmentId,
                type,
                quantity,
                "Movimiento de prueba",
                null,
                null);
    }

    private MovementAttempt executeMovement(
            MovementRequest request,
            CountDownLatch readyLatch,
            CountDownLatch startLatch) throws InterruptedException {

        readyLatch.countDown();

        if (!startLatch.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "Tiempo de espera agotado");
        }

        try {

            MovementResponse response = stockMovementService.create(
                    request,
                    "testadmin");

            return new MovementAttempt(response, null);

        } catch (ResponseStatusException exception) {

            return new MovementAttempt(null, exception);
        }
    }

    private int getCurrentStock() {

        return jdbcTemplate.queryForObject(
                "SELECT stock FROM products WHERE id = ?",
                Integer.class,
                productId);
    }

    private long countMovements() {

        return jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM stock_movements
                        WHERE product_id = ?
                        """,
                Long.class,
                productId);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class RollbackTestConfiguration {

        @Bean
        RollbackProbe rollbackProbe(JdbcTemplate jdbcTemplate) {
            return new RollbackProbe(jdbcTemplate);
        }
    }

    static class RollbackProbe {

        private final JdbcTemplate jdbcTemplate;

        private Long targetProductId;
        private Integer stockBeforeFailure;
        private Long movementsBeforeFailure;

        RollbackProbe(JdbcTemplate jdbcTemplate) {
            this.jdbcTemplate = jdbcTemplate;
        }

        @EventListener
        public void handleLowStockEvent(LowStockEvent event) {

            if (!event.productId().equals(targetProductId)) {
                return;
            }

            stockBeforeFailure = jdbcTemplate.queryForObject(
                    "SELECT stock FROM products WHERE id = ?",
                    Integer.class,
                    targetProductId);

            movementsBeforeFailure = jdbcTemplate.queryForObject(
                    """
                            SELECT COUNT(*)
                            FROM stock_movements
                            WHERE product_id = ?
                            """,
                    Long.class,
                    targetProductId);

            throw new ForcedRollbackException();
        }
    }

    static class ForcedRollbackException extends RuntimeException {
    }
}