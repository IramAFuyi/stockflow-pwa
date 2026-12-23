
package com.stockflow.integration;

import com.stockflow.config.TestcontainersConfiguration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Import(TestcontainersConfiguration.class)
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
class ProductPersistenceTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long categoryId;

    @BeforeEach
    void setUp() {

        assertEquals(
                "stockflow_test",
                jdbcTemplate.queryForObject(
                        "SELECT current_database()",
                        String.class));

        categoryId = jdbcTemplate.queryForObject(
                """
                        INSERT INTO categories (name, description)
                        VALUES (?, ?)
                        RETURNING id
                        """,
                Long.class,
                "Categoria-" + UUID.randomUUID(),
                "Categoria de pruebas");
    }

    private void insertProduct(
            String sku,
            String name,
            int stock,
            int minStock,
            Long categoryId) {

        jdbcTemplate.update(
                """
                        INSERT INTO products
                        (sku, name, stock, min_stock,
                         category_id, active, version)
                        VALUES (?, ?, ?, ?, ?, true, 0)
                        """,
                sku,
                name,
                stock,
                minStock,
                categoryId);
    }

    private String generateSku() {
        return "TEST-" + UUID.randomUUID();
    }

    @Test
    void shouldInsertValidProduct() {

        String sku = generateSku();

        insertProduct(
                sku, "Producto valido",
                10, 5, categoryId);

        Integer stock = jdbcTemplate.queryForObject(
                "SELECT stock FROM products WHERE sku = ?",
                Integer.class,
                sku);

        assertEquals(10, stock);
    }

    @Test
    void shouldRejectDuplicateSku() {

        String sku = generateSku();

        insertProduct(
                sku, "Producto original",
                10, 5, categoryId);

        assertThrows(
                DataIntegrityViolationException.class,
                () -> insertProduct(
                        sku, "Producto duplicado",
                        10, 5, categoryId));
    }

    @Test
    void shouldRejectNegativeStock() {

        assertThrows(
                DataIntegrityViolationException.class,
                () -> insertProduct(
                        generateSku(), "Producto invalido",
                        -5, 5, categoryId));
    }

    @Test
    void shouldRejectNegativeMinimumStock() {

        assertThrows(
                DataIntegrityViolationException.class,
                () -> insertProduct(
                        generateSku(), "Producto invalido",
                        10, -5, categoryId));
    }

    @Test
    void shouldRejectNonexistentCategory() {

        assertThrows(
                DataIntegrityViolationException.class,
                () -> insertProduct(
                        generateSku(), "Producto sin categoria",
                        10, 5, -1L));
    }

    @Test
    void shouldRejectNullName() {

        assertThrows(
                DataIntegrityViolationException.class,
                () -> insertProduct(
                        generateSku(), null,
                        10, 5, categoryId));
    }
}
