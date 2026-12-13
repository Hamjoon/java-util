package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfNull_Test {

    /**
     * Supplies a stream of arguments for {@link #throwIfNull_givenNonNullValue_doesNotThrow(Object, String)}.
     *
     * <p>All values are non‑null, covering primitive wrappers, strings, custom objects,
     * and a {@link Date}. The message column includes a normal string, {@code null},
     * and an empty string to verify that the method completely ignores the message
     * when the value is non‑null.
     */
    private static Stream<Arguments> nonNullValuesProvider() {
        return Stream.of(// String value, normal message
        of("non‑empty string", "Should be ignored"), // String value, empty message
        of("another string", ""), // Integer wrapper, normal message
        of(Integer.valueOf(42), "Irrelevant"), // Long wrapper, null message
        of(Long.valueOf(0L), null), // Custom object (Object)
        of(new Object(), "Custom message"), // Date instance, empty message
        of(new Date(), ""), // Boolean wrapper, normal message
        of(Boolean.TRUE, "Does not matter"));
    }

    @Test
    void throwIfNull_givenNullValue_throwsIllegalArgumentExceptionWithMessage() {
        // When the first argument is null the method must throw IllegalArgumentException
        // containing the supplied message.
        String expectedMessage = "Value must not be null";
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(null, expectedMessage)).withMessageContaining(expectedMessage);
    }

    @Test
    void throwIfNull_givenNonNullValue_doesNotThrow() {
        // Test with a String
        assertThatNoException().isThrownBy(() -> Convention.throwIfNull("some string", "msg"));
        // Test with an Integer
        assertThatNoException().isThrownBy(() -> Convention.throwIfNull(42, "msg"));
        // Test with a custom object
        Object custom = new Object();
        assertThatNoException().isThrownBy(() -> Convention.throwIfNull(custom, "msg"));
    }

    @Test
    void throwIfNull_givenEmptyMessage_stillThrowsWhenValueIsNull() {
        // The message may be empty; we only care that the exception is thrown with that exact message.
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(null, "")).withMessage("");
    }

    @Test
    void throwIfNull_givenMessageWithPlaceholders_isPreservedInException() {
        // The method does not perform any formatting – the message is passed through unchanged.
        String message = "Parameter %s cannot be null".formatted("target");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(null, message)).withMessageContaining("target");
    }
}
