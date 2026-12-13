package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfFalse_Test {

    /**
     * Provides a combination of {@code logic}, {@code message},
     * a flag indicating whether an exception is expected, and the
     * expected exception message (may be {@code null}).
     */
    private static Stream<Arguments> provideThrowIfFalseCases() {
        String longMessage = "A very long message that exceeds typical lengths. ";
        // 10 000 'a' characters
        String veryLongMessage = "a".repeat(10_000);
        String controlChars = "\u0000\u0001\u0002";
        return Stream.of(// --- basic cases -------------------------------------------------
        arguments(true, "should not be used", false, null), arguments(false, "invalid argument", true, "invalid argument"), arguments(false, null, true, null), // --- edge cases --------------------------------------------------
        arguments(true, null, false, null), arguments(true, "", false, ""), arguments(false, "", true, ""), arguments(false, "   ", true, "   "), arguments(false, longMessage, true, longMessage), // --- special characters -----------------------------------------
        arguments(false, "\nLine1\nLine2", true, "\nLine1\nLine2"), arguments(false, "测试中文 🚀", true, "测试中文 🚀"), arguments(false, controlChars, true, controlChars), // --- very large message -----------------------------------------
        arguments(false, veryLongMessage, true, veryLongMessage), // --- true with a short non‑empty message ----------------------
        arguments(true, "b", false, null));
    }

    @Test
    void testThrowIfFalse_whenFalse() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(false, "validation failed")).withMessageContaining("validation failed");
    }

    @Test
    void testThrowIfFalse_whenTrue() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(true, "should not be used"));
    }

    @ParameterizedTest(name = "[{index}] logic={0}, message={1}")
    @MethodSource("provideThrowIfFalseCases")
    void testThrowIfFalse_parameterised(boolean logic, String message, boolean expectException, String expectedMessage) {
        if (expectException) {
            // Verify that an IllegalArgumentException is thrown and that its message
            // exactly matches the expectedMessage (which may be null).
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(logic, message)).extracting(Throwable::getMessage).isEqualTo(expectedMessage);
        } else {
            // No exception should be thrown when the logic is true, regardless of the message.
            assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(logic, message));
        }
    }
}
