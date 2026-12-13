package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toByte_Test {

    /**
     * A mock {@link Converter} – not used by the method but required for the signature.
     */
    @Mock
    Converter converter;

    /**
     * Provides a matrix of inputs for the additional test scenarios.
     *
     * Each argument consists of:
     *   - the {@code from} value (Boolean, Boolean constructed via new, null, etc.)
     *   - the {@code Converter} instance (null, a mock that throws, a real DefaultConverter)
     *   - the expected {@link Byte} result (or {@code null} when an exception is expected)
     *   - a description used only for readability inside the test.
     */
    private static Stream<Arguments> provideAdditionalCases() {
        // A mock Converter that throws on any method call – used to prove the method never touches it.
        Converter throwingMock = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        // A mock Converter that does nothing – serves as a stand‑in for a “real” converter.
        Converter harmlessMock = mock(Converter.class);
        return Stream.of(// true + normal (null) converter
        arguments(Boolean.TRUE, null, CommonValues.BYTE_ONE, "TRUE with null converter"), // false + normal (null) converter
        arguments(Boolean.FALSE, null, CommonValues.BYTE_ZERO, "FALSE with null converter"), // true + throwing mock converter
        arguments(Boolean.TRUE, throwingMock, CommonValues.BYTE_ONE, "TRUE with throwing mock converter"), // false + throwing mock converter
        arguments(Boolean.FALSE, throwingMock, CommonValues.BYTE_ZERO, "FALSE with throwing mock converter"), // true + harmless mock converter
        arguments(Boolean.TRUE, harmlessMock, CommonValues.BYTE_ONE, "TRUE with harmless mock converter"), // false + harmless mock converter
        arguments(Boolean.FALSE, harmlessMock, CommonValues.BYTE_ZERO, "FALSE with harmless mock converter"), // new Boolean(true) (constructor) + null converter
        arguments(new Boolean(true), null, CommonValues.BYTE_ONE, "new Boolean(true) with null converter"), // new Boolean(false) (constructor) + null converter
        arguments(new Boolean(false), null, CommonValues.BYTE_ZERO, "new Boolean(false) with null converter"));
    }

    @Test
    void toByte_givenTrueBoolean_returnsByteOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        Byte result = BooleanConversions.toByte(source, converter);
        // THEN
        assertEquals(CommonValues.BYTE_ONE, result, "Converting Boolean.TRUE should yield CommonValues.BYTE_ONE");
    }

    @Test
    void toByte_givenFalseBoolean_returnsByteZero() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        Byte result = BooleanConversions.toByte(source, converter);
        // THEN
        assertEquals(CommonValues.BYTE_ZERO, result, "Converting Boolean.FALSE should yield CommonValues.BYTE_ZERO");
    }

    @Test
    void toByte_givenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toByte(source, converter), "Converting a null source should throw NullPointerException due to autounboxing");
    }

    @Test
    void toByte_givenNonBoolean_throwsClassCastException() {
        // GIVEN
        Object source = "not a boolean";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toByte(source, converter), "Converting a non‑Boolean object should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideAdditionalCases")
    void toByte_additionalScenarios(Object from, Converter conv, Byte expected, String _description) {
        // WHEN
        Byte result = BooleanConversions.toByte(from, conv);
        // THEN
        assertEquals(expected, result, () -> "Expected conversion result to be " + expected + " for case: " + _description);
        // If we supplied the throwing mock, verify that no interaction happened.
        if (conv != null && mockingDetails(conv).isMock()) {
            verifyNoInteractions(conv);
        }
    }
}
