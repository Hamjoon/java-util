package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfNullOrEmpty_Test {

    /**
     * Supplies combinations of {@code value} (null or empty) and {@code message}
     * (null, empty, or a regular string) as described in the JSON test cases.
     */
    static Stream<Arguments> nullOrEmptyValueAndMessageProvider() {
        return Stream.of(// value null / empty, message non‑null
        Arguments.of(null, "Value must not be null or empty"), Arguments.of("", "Empty string not allowed"), // value null / empty, message null
        Arguments.of(null, null), Arguments.of("", null), // value null / empty, message empty string
        Arguments.of(null, ""), Arguments.of("", ""));
    }

    /**
     * Verifies that a {@code null} or empty {@code String} causes an
     * {@link IllegalArgumentException} with the supplied message.
     */
    @ParameterizedTest
    @NullAndEmptySource
    void testThrowIfNullOrEmpty_whenNullOrEmpty(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(value, "myMessage")).withMessageContaining("myMessage");
    }

    /**
     * Verifies that a non‑null, non‑empty {@code String} does **not** cause an exception.
     */
    @ParameterizedTest
    @NullAndEmptySource
    void testThrowIfNullOrEmpty_whenNotNullOrEmpty(String ignored) {
        // Use a concrete non‑null, non‑empty value; the parameter is ignored.
        assertThatNoException().isThrownBy(() -> Convention.throwIfNullOrEmpty("validValue", "myMessage"));
    }

    /**
     * Additional scenarios where the {@code value} is {@code null} or empty
     * and the {@code message} itself may be {@code null} or empty.
     * <p>
     * The test asserts that an {@link IllegalArgumentException} is thrown and
     * that its message exactly matches the supplied {@code message}
     * (including {@code null} and empty strings).
     */
    @ParameterizedTest
    @MethodSource("nullOrEmptyValueAndMessageProvider")
    void testThrowIfNullOrEmpty_nullOrEmptyValuesWithVariousMessages(String value, String message) {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(value, message)).satisfies(ex -> {
            // Assert that the exception's message is exactly the one we passed.
            assertThat(ex.getMessage()).isEqualTo(message);
        });
    }
}
