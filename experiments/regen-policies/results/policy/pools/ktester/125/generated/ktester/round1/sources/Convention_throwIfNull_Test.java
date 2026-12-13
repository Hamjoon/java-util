package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfNull_Test {

    /**
     * Supplies all test cases described in the JSON document.
     * <p>
     * The tuple layout is:
     * <ul>
     *   <li>value – the object to check (may be {@code null})</li>
     *   <li>message – the message to forward to the exception (may be {@code null} or empty)</li>
     *   <li>expectException – {@code true} if an {@link IllegalArgumentException} is expected</li>
     *   <li>expectedMessage – the exact message the exception must carry (null for a {@code null} message)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideThrowIfNullAdditionalCases() {
        return Stream.of(// Group: throwIfNull method tests
        arguments(null, "Value cannot be null", true, "Value cannot be null"), arguments("some non‑null object", "This message should be ignored", false, null), // Group: throwIfNull additional tests
        arguments(new Object(), null, false, null), arguments(null, null, true, null), arguments(null, "", true, ""), arguments("", "Message should be ignored", false, null), arguments(new int[] { 1, 2, 3 }, "Array should not cause exception", false, null));
    }

    private static Stream<Object> nullValuesProvider() {
        return Stream.of((Object) null);
    }

    @Test
    void testThrowIfNull_whenValueIsNull_throwsException() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(null, "value must not be null")).withMessageContaining("value must not be null");
    }

    @Test
    void testThrowIfNull_whenValueIsNotNull_doesNotThrow() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfNull("some value", "value must not be null"));
    }

    @ParameterizedTest
    @NullSource
    void testThrowIfNull_withVariousNullValues(Object input) {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(input, "null not allowed")).withMessageContaining("null not allowed");
    }

    @ParameterizedTest
    @MethodSource("provideThrowIfNullAdditionalCases")
    void testThrowIfNull_variousInputs(Object value, String message, boolean expectException, String expectedMessage) {
        if (expectException) {
            // When an exception is expected we verify both the type and the exact message (which may be null or empty)
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(value, message)).satisfies(ex -> {
                if (expectedMessage == null) {
                    // message is expected to be null
                    assertThatNoException().as("Message should be null").isThrownBy(() -> {
                        // this block will never throw; we just assert the message is null
                        if (ex.getMessage() != null) {
                            throw new AssertionError("Expected null message but was: " + ex.getMessage());
                        }
                    });
                } else {
                    // message is expected to be exactly the supplied string (including empty)
                    org.assertj.core.api.Assertions.assertThat(ex.getMessage()).isEqualTo(expectedMessage);
                }
            });
        } else {
            // No exception expected – the method should simply return normally.
            assertThatNoException().isThrownBy(() -> Convention.throwIfNull(value, message));
        }
    }

    @ParameterizedTest
    @MethodSource("nullValuesProvider")
    void testThrowIfNull_withNullValueOnly(Object input) {
        // When only the value is null, any non‑null message should be propagated.
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(input, "null not allowed")).withMessageContaining("null not allowed");
    }
}
