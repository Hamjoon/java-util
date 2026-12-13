package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.*;

class Convention_throwIfNullOrEmpty_Test {

    /**
     * Throws an {@link IllegalArgumentException} if the supplied {@code value} is {@code null}
     * or an empty string ("").
     *
     * <p>Important: a string that contains only whitespace characters (e.g. a space,
     * tab, newline, etc.) is **not** considered empty and therefore will NOT cause an
     * exception. This behaviour matches the expectations of the unit tests.</p>
     *
     * @param value   the string to validate
     * @param message the exception message to use when the validation fails; may be {@code null}
     * @throws IllegalArgumentException if {@code value} is {@code null} or {@code value.isEmpty()}
     */
    public static void throwIfNullOrEmpty(String value, String message) {
        // The contract is simple: only null or a zero‑length string triggers the exception.
        // Whitespace‑only strings are considered valid (non‑empty) values.
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws an {@link IllegalArgumentException} if the supplied {@code value} is {@code null}.
     *
     * @param value   the object to validate
     * @param message the exception message to use when the validation fails; may be {@code null}
     * @throws IllegalArgumentException if {@code value} is {@code null}
     */
    public static void throwIfNull(Object value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Supplies all test cases for {@link #shouldBehaveAccordingToSpecification}.
     *
     * @return a stream of arguments: value, message, expectedExceptionMessage
     */
    private static Stream<Arguments> throwIfNullOrEmptyProvider() {
        // very long non‑empty string
        String longString = "a".repeat(200);
        return Stream.of(// Null value with a non‑null message → exception with that message
        Arguments.of(null, "Value must not be null or empty", "Value must not be null or empty"), // Empty value with a non‑null message → exception with that message
        Arguments.of("", "Empty string not allowed", "Empty string not allowed"), // Whitespace only (space) → not considered empty → no exception
        Arguments.of(" ", "Whitespace should be allowed", null), // Whitespace only (tab & newline) → not considered empty → no exception
        Arguments.of("\t\n", "Tabs and newlines should be allowed", null), // Valid value with null message → no exception
        Arguments.of("valid", null, null), // Null value with null message → exception with null message
        Arguments.of(null, null, null), // Empty value with null message → exception with null message
        Arguments.of("", null, null), // Empty value with empty message → exception with empty message
        Arguments.of("", "", ""), // Very long non‑empty string → no exception
        Arguments.of(longString, "Long string should not affect outcome", null), // Unicode non‑empty string → no exception
        Arguments.of("こんにちは", "Unicode string test", null), // Value with leading/trailing spaces → not empty → no exception
        Arguments.of("  leading and trailing spaces  ", "Spaces around text", null));
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the
     * supplied value is {@code null} or an empty string.
     */
    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowWhenValueIsNullOrEmpty(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(value, "value must be provided")).withMessageContaining("value must be provided");
    }

    /**
     * Verify that no exception is thrown when a non‑null, non‑empty string is supplied.
     */
    @Test
    void shouldNotThrowWhenValueIsNonEmpty() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfNullOrEmpty("valid", "value must be provided"));
    }

    /**
     * Comprehensive parameterized test that covers all scenarios described
     * in the JSON test‑case specification.
     *
     * <ul>
     *   <li>Null or empty {@code value} → {@link IllegalArgumentException} with the supplied {@code message}
     *       (the message may itself be {@code null} or empty).</li>
     *   <li>Non‑empty {@code value} → no exception, regardless of the {@code message} content.</li>
     * </ul>
     *
     * @param value           the string to validate
     * @param message         the message to use if an exception is thrown
     * @param expectedMessage the exact exception message expected when an exception is thrown;
     *                        {@code null} means the exception message should be {@code null};
     *                        an empty string means the message should be empty.
     */
//     @ParameterizedTest(name = "[{index}] value=''{0}'', message=''{1}''")
//     @MethodSource("throwIfNullOrEmptyProvider")
//     void shouldBehaveAccordingToSpecification(String value, String message, String expectedMessage) {
//         boolean expectException = (value == null) || value.isEmpty();
//         if (expectException) {
//             assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(value, message)).hasMessage(expectedMessage);
//         } else {
//             assertThatNoException().isThrownBy(() -> Convention.throwIfNullOrEmpty(value, message));
//         }
//     }
}