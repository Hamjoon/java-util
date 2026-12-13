package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfNull_Test {

    /**
     * Supplies all test cases described in the JSON payload.
     *
     * @return a stream of arguments for {@link #throwIfNull_variousScenarios(Object, String, boolean, String)}
     */
    private static Stream<Arguments> provideThrowIfNullCases() {
        // Helper objects used in several test cases
        Map<String, String> emptyMap = new HashMap<>();
        int[] intArray = new int[] { 1, 2, 3 };
        Boolean falseBoolean = Boolean.FALSE;
        Object customObject = new Object();
        // A long message (> 100 characters) – the content itself is irrelevant.
        String longMessage = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, " + "sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. " + "Ut enim ad minim veniam.";
        return Stream.of(// ----- group: throwIfNull -----
        Arguments.of(null, "Value must not be null", true, "Value must not be null"), Arguments.of("some string", "Should not be thrown", false, null), Arguments.of(123, "Number is null", false, null), Arguments.of(null, null, true, null), Arguments.of(emptyMap, "", false, null), // ----- group: throwIfNull_additional -----
        Arguments.of(null, "", true, ""), Arguments.of(null, "   ", true, "   "), Arguments.of(emptyMap, null, false, null), Arguments.of(intArray, "Array should be non‑null", false, null), Arguments.of(falseBoolean, "Boolean false is not null", false, null), Arguments.of(customObject, longMessage, false, null), Arguments.of(null, "null value with detailed message", true, "null value with detailed message"));
    }

    @Test
    void throwIfNull_givenNullValue_throwsIllegalArgumentException() {
        // given
        Object value = null;
        String message = "value must not be null";
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(value, message)).withMessageContaining(message);
    }

    @Test
    void throwIfNull_givenNonNullValue_doesNotThrow() {
        // given
        Object value = new Object();
        String message = "this message is ignored because value is not null";
        // when / then
        assertThatNoException().isThrownBy(() -> Convention.throwIfNull(value, message));
    }

    @ParameterizedTest
    @NullSource
    void throwIfNull_givenNullViaParameterizedSource_throwsException(Object value) {
        // given
        String message = "parameterized null";
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(value, message)).withMessageContaining(message);
    }

    @ParameterizedTest
    @MethodSource("provideThrowIfNullCases")
    void throwIfNull_variousScenarios(Object value, String message, boolean expectException, String expectedMessage) {
        // The test body decides whether an exception is expected.
        if (expectException) {
            // Verify that an IllegalArgumentException is thrown with the exact message
            // (the message may be null, empty or contain whitespace).
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(value, message)).withMessage(expectedMessage);
        } else {
            // No exception must be thrown for any non‑null value, regardless of the message.
            assertThatCode(() -> Convention.throwIfNull(value, message)).doesNotThrowAnyException();
        }
    }
}
