package com.app.sweetgift.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Тести для класів виключень.
 */
@DisplayName("Тести класів виключень")
public class ExceptionTest {

    // ─── SweetGiftException ───────────────────────────────────────────────────

    @Test
    @DisplayName("SweetGiftException: конструктор з повідомленням")
    void testSweetGiftExceptionMessage() {
        SweetGiftException ex = new SweetGiftException("Test error");
        assertThat(ex.getMessage()).isEqualTo("Test error");
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("SweetGiftException: конструктор з повідомленням та причиною")
    void testSweetGiftExceptionMessageAndCause() {
        RuntimeException cause = new RuntimeException("Root cause");
        SweetGiftException ex = new SweetGiftException("Wrapper error", cause);
        assertThat(ex.getMessage()).isEqualTo("Wrapper error");
        assertThat(ex.getCause()).isEqualTo(cause);
    }

    // ─── DatabaseException ────────────────────────────────────────────────────

    @Test
    @DisplayName("DatabaseException: конструктор з повідомленням")
    void testDatabaseExceptionMessage() {
        DatabaseException ex = new DatabaseException("DB connection failed");
        assertThat(ex.getMessage()).isEqualTo("DB connection failed");
        assertThat(ex).isInstanceOf(SweetGiftException.class);
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("DatabaseException: конструктор з повідомленням та причиною")
    void testDatabaseExceptionMessageAndCause() {
        Exception cause = new Exception("SQL error");
        DatabaseException ex = new DatabaseException("Query failed", cause);
        assertThat(ex.getMessage()).isEqualTo("Query failed");
        assertThat(ex.getCause()).isEqualTo(cause);
    }

    @Test
    @DisplayName("DatabaseException: успішно кидається та перехоплюється")
    void testDatabaseExceptionThrown() {
        assertThatThrownBy(() -> {
            throw new DatabaseException("DB unavailable");
        })
                .isInstanceOf(DatabaseException.class)
                .isInstanceOf(SweetGiftException.class)
                .hasMessage("DB unavailable");
    }

    // ─── ValidationException ──────────────────────────────────────────────────

    @Test
    @DisplayName("ValidationException: конструктор з повідомленням")
    void testValidationExceptionMessage() {
        ValidationException ex = new ValidationException("Invalid input");
        assertThat(ex.getMessage()).isEqualTo("Invalid input");
        assertThat(ex).isInstanceOf(SweetGiftException.class);
    }

    @Test
    @DisplayName("ValidationException: конструктор з повідомленням та причиною")
    void testValidationExceptionMessageAndCause() {
        IllegalArgumentException cause = new IllegalArgumentException("bad arg");
        ValidationException ex = new ValidationException("Validation failed", cause);
        assertThat(ex.getMessage()).isEqualTo("Validation failed");
        assertThat(ex.getCause()).isEqualTo(cause);
    }

    @Test
    @DisplayName("ValidationException: успішно кидається та перехоплюється")
    void testValidationExceptionThrown() {
        assertThatThrownBy(() -> {
            throw new ValidationException("Field required");
        })
                .isInstanceOf(ValidationException.class)
                .isInstanceOf(SweetGiftException.class)
                .hasMessage("Field required");
    }
}
