package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfNullOrEmpty_Test {

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the
     * supplied value is {@code null} or an empty string. The exception
     * message must contain the custom message passed to the method.
     */
    @ParameterizedTest
    @NullAndEmptySource
    void testThrowIfNullOrEmpty_whenNullOrEmpty(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(value, "custom message")).withMessageContaining("custom message");
    }

    /**
     * Verify that no exception is thrown when a non‑null, non‑empty
     * string is supplied.
     */
    @Test
    void testThrowIfNullOrEmpty_whenNotNullOrEmpty() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfNullOrEmpty("valid", "custom message"));
    }

    /**
     * Demonstrate that the method works correctly when the custom
     * message itself is {@code null}. The method only cares about the
     * value argument, so no exception should be thrown for a valid
     * string even if the message is {@code null}.
     */
    @Test
    void testThrowIfNullOrEmpty_withNullMessage_andValidValue() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfNullOrEmpty("valid", null));
    }

    /**
     * Verify that a {@code null} message is still propagated when the
     * value is invalid. The exception should be thrown and its message
     * will be {@code null} (or empty), which is acceptable for this
     * utility method.
     */
    @ParameterizedTest
    @NullAndEmptySource
    void testThrowIfNullOrEmpty_withNullMessage_andInvalidValue(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(value, null));
    }
}