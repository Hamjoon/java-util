package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfFalse_Test {

    /**
     * Message used for the assertions – initialised in {@code @BeforeEach}.
     */
    private String message;

    /**
     * A true boolean value – initialised in {@code @BeforeEach}.
     */
    private boolean trueLogic;

    /**
     * A false boolean value – initialised in {@code @BeforeEach}.
     */
    private boolean falseLogic;

    @BeforeEach
    void setupBeforeEach() {
        // Given – initialise the data used by each test.
        message = "validation failed";
        trueLogic = true;
        falseLogic = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        // Reset fields to help the garbage collector (optional).
        message = null;
    }

    private static Stream<Arguments> provideBaseCases() {
        return Stream.of(// true → no exception (message ignored)
        Arguments.of(true, "any message", false, null), // false → exception with supplied message
        Arguments.of(false, "Invalid argument", true, "Invalid argument"), // false + null message → exception with null message
        Arguments.of(false, null, true, null), // false + empty string → exception with empty message
        Arguments.of(false, "", true, ""), // true + null message → no exception
        Arguments.of(true, null, false, null));
    }

    private static Stream<Arguments> provideAdditionalCases() {
        String longMessage = generateLongString(1000);
        return Stream.of(// true + empty string → no exception
        Arguments.of(true, "", false, null), // true + long message → no exception
        Arguments.of(true, longMessage, false, null), // false + whitespace only → exception preserving whitespace
        Arguments.of(false, "   ", true, "   "), // false + long message → exception with exact long message
        Arguments.of(false, longMessage, true, longMessage), // false + Unicode (Cyrillic) → exception preserving Unicode
        Arguments.of(false, "Ошибка", true, "Ошибка"), // false + special symbols → exception preserving symbols
        Arguments.of(false, "!@#$%^&*()", true, "!@#$%^&*()"), // true + Unicode + emoji → no exception
        Arguments.of(true, "Unicode 🌟 message", false, null), // true + only special symbols → no exception
        Arguments.of(true, "!@#$%^&*()", false, null));
    }

    private static Stream<Arguments> provideEdgeCases() {
        return Stream.of(// false + newline character
        Arguments.of(false, "\n", true, "\n"), // false + tab character
        Arguments.of(false, "\t", true, "\t"), // false + mixed whitespace (space, newline, tab, space)
        Arguments.of(false, " \n\t ", true, " \n\t "));
    }

    private static String generateLongString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append('a');
        }
        return sb.toString();
    }

    @Test
    void testThrowIfFalse_whenFalse() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(falseLogic, message)).withMessageContaining(message);
    }

    @Test
    void testThrowIfFalse_whenTrue() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(trueLogic, message));
    }

    /**
     * Additional parameterised test to verify that the method behaves correctly
     * for a mixture of true/false values supplied via the test data source.
     */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void testThrowIfFalse_parameterised(boolean logic) {
        if (logic) {
            assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(logic, message));
        } else {
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(logic, message)).withMessageContaining(message);
        }
    }

    @ParameterizedTest(name = "[{index}] logic={0}, message={1}")
    @MethodSource("provideBaseCases")
    void testThrowIfFalse_base(boolean logic, String msg, boolean expectException, String expectedMessage) {
        if (expectException) {
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(logic, msg)).satisfies(ex -> assertThat(ex.getMessage()).isEqualTo(expectedMessage));
        } else {
            assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(logic, msg));
        }
    }

    @ParameterizedTest(name = "[{index}] logic={0}, message={1}")
    @MethodSource("provideAdditionalCases")
    void testThrowIfFalse_additional(boolean logic, String msg, boolean expectException, String expectedMessage) {
        if (expectException) {
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(logic, msg)).satisfies(ex -> assertThat(ex.getMessage()).isEqualTo(expectedMessage));
        } else {
            assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(logic, msg));
        }
    }

    @ParameterizedTest(name = "[{index}] logic={0}, message={1}")
    @MethodSource("provideEdgeCases")
    void testThrowIfFalse_edgeCases(boolean logic, String msg, boolean expectException, String expectedMessage) {
        if (expectException) {
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(logic, msg)).satisfies(ex -> assertThat(ex.getMessage()).isEqualTo(expectedMessage));
        } else {
            assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(logic, msg));
        }
    }
}
