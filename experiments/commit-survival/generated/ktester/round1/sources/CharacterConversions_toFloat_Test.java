package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toFloat_Test {

    /**
     * Mocked Converter – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter converter;

    private static Stream<Arguments> validCharacterProvider() {
        return Stream.of(// primitive char (auto‑boxed) – 'a'
        arguments('a', 97.0f), // Character object – 'Z'
        arguments(Character.valueOf('Z'), 90.0f), // Non‑ASCII Unicode symbol – ©
        arguments('\u00A9', 169.0f));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// String
        arguments("123"), // Integer
        arguments(Integer.valueOf(5)), // Boolean
        arguments(Boolean.TRUE), // Float
        arguments(Float.valueOf(1.23f)), // Double
        arguments(Double.valueOf(2.34)), // Long
        arguments(Long.valueOf(123L)), // Byte
        arguments(Byte.valueOf((byte) 10)), // Short
        arguments(Short.valueOf((short) 20)), // BigInteger
        arguments(new BigInteger("123")), // BigDecimal
        arguments(new BigDecimal("1.23")), // AtomicInteger
        arguments(new AtomicInteger(5)), // AtomicBoolean
        arguments(new AtomicBoolean(true)), // AtomicLong
        arguments(new AtomicLong(10L)), // char array
        arguments(new char[] { 'a' }), // generic Object
        arguments(new Object()));
    }

    private static Stream<Arguments> boundaryCharacterProvider() {
        return Stream.of(// Minimum Unicode code point
        arguments('\u0000', 0.0f), // Maximum char value
        arguments('\uFFFF', 65535.0f), // High surrogate
        arguments('\uD800', 55296.0f), // Low surrogate
        arguments('\uDC00', 56320.0f));
    }

    private static Stream<Arguments> additionalValidCharacterProvider() {
        return Stream.of(// Digit character
        arguments('5', 53.0f), // Space
        arguments(' ', 32.0f), // Line‑feed
        arguments('\n', 10.0f), // Horizontal tab
        arguments('\t', 9.0f), // Explicit Character wrapper
        arguments(Character.valueOf('x'), 120.0f));
    }

    private static Stream<Arguments> otherWrapperProvider() {
        return Stream.of(arguments(Float.valueOf(1.23f)), arguments(Double.valueOf(2.34)), arguments(Long.valueOf(123L)), arguments(Byte.valueOf((byte) 10)), arguments(Short.valueOf((short) 20)), arguments(new BigInteger("123")), arguments(new BigDecimal("1.23")), arguments(new AtomicInteger(5)), arguments(new AtomicBoolean(true)), arguments(new AtomicLong(10L)), arguments(new char[] { 'a' }), arguments(new Object()));
    }

    @Test
    void toFloat_WithCharacter_returnsCorrectFloat() {
        // given
        // ASCII 65
        Character input = 'A';
        // when
        float result = CharacterConversions.toFloat(input, converter);
        // then
        assertEquals(65.0f, result, 0.00001f, "Casting a Character 'A' to float should yield its numeric value 65.0f");
    }

    @Test
    void toFloat_WithCharPrimitiveWrappedInObject_returnsCorrectFloat() {
        // given
        // ASCII 122
        Object input = Character.valueOf('z');
        // when
        float result = CharacterConversions.toFloat(input, converter);
        // then
        assertEquals(122.0f, result, 0.00001f, "Casting a Character 'z' to float should yield its numeric value 122.0f");
    }

    @Test
    void toFloat_WithNull_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toFloat(input, converter), "Casting null to char should throw NullPointerException");
    }

    @Test
    void toFloat_WithIncompatibleType_throwsClassCastException() {
        // given
        Object input = Integer.valueOf(10);
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toFloat(input, converter), "Casting a non‑Character object to char should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Valid character conversions (primitive char or Character)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("validCharacterProvider")
    void toFloat_ValidCharacters_ReturnsCorrectFloat(Object from, float expected) {
        // when
        float result = CharacterConversions.toFloat(from, converter);
        // then
        assertEquals(expected, result, 0.00001f, () -> "Casting '" + from + "' should yield " + expected);
    }

    /* -------------------------------------------------------------
     *  Invalid conversions – type mismatch (expect ClassCastException)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} (type {1}) → ClassCastException")
    @MethodSource("invalidTypeProvider")
    void toFloat_InvalidTypes_ThrowsClassCastException(Object from) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toFloat(from, converter), () -> "Casting a " + (from == null ? "null" : from.getClass().getSimpleName()) + " to char should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Invalid conversion – null source (expect NullPointerException)
     * ------------------------------------------------------------- */
    @Test
    void toFloat_NullSource_ThrowsNullPointerException() {
        Object input = null;
        assertThrows(NullPointerException.class, () -> CharacterConversions.toFloat(input, converter), "Casting null to char should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Converter parameter ignored (non‑null mock)
     * ------------------------------------------------------------- */
    @Test
    void toFloat_WithNonNullConverter_IgnoresConverter() {
        Object input = 'b';
        float result = CharacterConversions.toFloat(input, converter);
        assertEquals(98.0f, result, 0.00001f, "Method should ignore the supplied Converter and return 98.0f for 'b'");
    }

    /* -------------------------------------------------------------
     *  Boundary character values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from=\\u{0}{1} → expected={2}")
    @MethodSource("boundaryCharacterProvider")
    void toFloat_BoundaryValues_ReturnCorrectFloat(Object from, float expected) {
        float result = CharacterConversions.toFloat(from, converter);
        assertEquals(expected, result, 0.00001f, () -> "Boundary char " + from + " should convert to " + expected);
    }

    /* -------------------------------------------------------------
     *  Additional valid characters (space, newline, tab, digit, etc.)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("additionalValidCharacterProvider")
    void toFloat_AdditionalValidCharacters_ReturnCorrectFloat(Object from, float expected) {
        float result = CharacterConversions.toFloat(from, converter);
        assertEquals(expected, result, 0.00001f, () -> "Character '" + from + "' should convert to " + expected);
    }

    /* -------------------------------------------------------------
     *  Converter side‑effects ignored (mock that throws if used)
     * ------------------------------------------------------------- */
    @Test
    void toFloat_WithThrowingConverter_IgnoresConverterAndSucceeds() {
        // Create a mock Converter that throws on any method call.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        Object input = 'c';
        float result = CharacterConversions.toFloat(input, throwingConverter);
        assertEquals(99.0f, result, 0.00001f, "Even when the Converter throws, toFloat should ignore it and return 99.0f");
    }

    /* -------------------------------------------------------------
     *  Invalid conversions – other wrapper types (duplicate of earlier group,
     *  kept for completeness and explicit grouping)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} (type {1}) → ClassCastException")
    @MethodSource("otherWrapperProvider")
    void toFloat_OtherWrapperTypes_ThrowClassCastException(Object from) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toFloat(from, converter), () -> "Casting a " + (from == null ? "null" : from.getClass().getSimpleName()) + " to char should throw ClassCastException");
    }
}
