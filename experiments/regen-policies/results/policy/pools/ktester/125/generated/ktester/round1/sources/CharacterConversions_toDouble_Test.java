package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import java.util.stream.Stream;
// <-- added static import
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toDouble_Test {

    @Mock
    private Converter // not used by the method but required for the signature
    mockConverter;

    static Stream<Arguments> validCharProvider() {
        return Stream.of(Arguments.of('A', 65.0), Arguments.of('\u0000', 0.0), Arguments.of('\uFFFF', 65535.0));
    }

    static Stream<Arguments> edgeUnicodeProvider() {
        return Stream.of(// high‑surrogate
        Arguments.of('\uD800', 55296.0), // low‑surrogate
        Arguments.of('\uDC00', 56320.0), // typical high‑range BMP character
        Arguments.of('\u7FFF', 32767.0));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// null 'from' (converter may be null or non‑null – both lead to NPE)
        Arguments.of((Object) null, NullPointerException.class), // Wrong types
        Arguments.of(Integer.valueOf(123), ClassCastException.class), Arguments.of("A", ClassCastException.class), Arguments.of(Double.valueOf(12.34), ClassCastException.class), Arguments.of(Boolean.TRUE, ClassCastException.class), Arguments.of(new Object(), ClassCastException.class));
    }

    static Stream<Arguments> additionalClassCastProvider() {
        return Stream.of(Arguments.of(Double.valueOf(12.34)), Arguments.of(Boolean.FALSE), Arguments.of(new Object()));
    }

    @Test
    void toDouble_WithCharacter_ReturnsCorrectDouble() {
        // GIVEN
        // Unicode value 65
        Character input = 'A';
        // WHEN
        double result = CharacterConversions.toDouble(input, mockConverter);
        // THEN
        assertEquals(65.0d, result, "The double value should match the char's numeric value");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_WithPrimitiveCharBoxed_ReturnsCorrectDouble() {
        // GIVEN
        // autoboxed to Character, value 122
        Object input = 'z';
        // WHEN
        double result = CharacterConversions.toDouble(input, mockConverter);
        // THEN
        assertEquals(122.0d, result, "The double value should match the char's numeric value");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_WithInvalidType_ThrowsClassCastException() {
        // GIVEN
        Object input = "not a char";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toDouble(input, mockConverter), "Casting a non‑character object should throw ClassCastException");
    }

    @Test
    void toDouble_WithNull_ThrowsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toDouble(input, mockConverter), "Casting null to a primitive char should throw NullPointerException");
    }

    /**
     * Valid character conversions **
     */
    @ParameterizedTest(name = "[{index}] convert ''{0}'' → {1}")
    @MethodSource("validCharProvider")
    void toDouble_ValidCharacters_ReturnsExpectedDouble(Character from, double expected) {
        double result = CharacterConversions.toDouble(from, mockConverter);
        assertEquals(expected, result, 0.0, () -> "Expected double value " + expected + " for character '" + from + "'");
        verifyNoInteractions(mockConverter);
    }

    /**
     * Edge Unicode character conversions **
     */
    @ParameterizedTest(name = "[{index}] edge char ''{0}'' → {1}")
    @MethodSource("edgeUnicodeProvider")
    void toDouble_EdgeUnicodeCharacters_ReturnsExpectedDouble(Character from, double expected) {
        double result = CharacterConversions.toDouble(from, mockConverter);
        assertEquals(expected, result, 0.0, () -> "Expected double value " + expected + " for edge character '" + from + "'");
        verifyNoInteractions(mockConverter);
    }

    /**
     * Invalid input handling – expect exceptions **
     */
    @ParameterizedTest(name = "[{index}] from={0} ⇒ throws {1}")
    @MethodSource("invalidInputProvider")
    void toDouble_InvalidInputs_ThrowsExpectedException(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterConversions.toDouble(from, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
        verifyNoInteractions(mockConverter);
    }

    /**
     * Converter side‑effect verification **
     */
    @Test
    void toDouble_WithConverterThatThrowsIfCalled_StillReturnsValue() {
        // GIVEN – a mock that throws on any method call
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should never be called");
        });
        // Unicode 66
        Character input = 'B';
        // WHEN – method should ignore the converter
        double result = CharacterConversions.toDouble(input, throwingConverter);
        // THEN – correct numeric conversion and no interaction with the mock
        assertEquals(66.0, result, 0.0, "Method must return widened double value even when converter throws");
        verifyNoInteractions(throwingConverter);
    }

    /**
     * Additional ClassCastException scenarios (explicit) **
     */
    @ParameterizedTest(name = "[{index}] from={0} ⇒ throws ClassCastException")
    @MethodSource("additionalClassCastProvider")
    void toDouble_AdditionalClassCastScenarios_ThrowsClassCastException(Object from) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toDouble(from, mockConverter), () -> "Expected ClassCastException for input: " + from);
        verifyNoInteractions(mockConverter);
    }

    /**
     * Null 'from' with non‑null converter **
     */
    @Test
    void toDouble_NullFrom_WithNonNullConverter_ThrowsNullPointerException() {
        // GIVEN
        // non‑null mock
        Converter anyConverter = mockConverter;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toDouble(null, anyConverter), "Null 'from' must cause NullPointerException even when converter is non‑null");
        verifyNoInteractions(anyConverter);
    }
}
