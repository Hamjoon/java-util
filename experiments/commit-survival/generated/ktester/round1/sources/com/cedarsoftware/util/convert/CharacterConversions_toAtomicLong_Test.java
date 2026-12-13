package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicLong_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Minimal stub implementation of {@link Converter} used only for the
     * “non‑null converter” test. The real {@code Converter} class is not needed
     * because {@link CharacterConversions#toAtomicLong(Object, Converter)} never
     * invokes any method on it.
     *
     * Note: {@code Converter} is a class (not an interface), therefore we extend it.
     */
//     private static class DummyConverter extends Converter {
        // No implementation required.
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(Arguments.of("Converts 'A' (65) to AtomicLong", Character.valueOf('A'), 65L), Arguments.of("Converts '\\u00FF' (255) to AtomicLong", Character.valueOf('\u00FF'), 255L), Arguments.of("Converts '\\uFFFF' (65535) to AtomicLong", Character.valueOf('\uFFFF'), 65535L));
    }

    private static Stream<Arguments> zeroAndControlProvider() {
        return Stream.of(Arguments.of("Null character '\\u0000' -> 0", Character.valueOf('\u0000'), 0L), Arguments.of("Newline '\\n' -> 10", Character.valueOf('\n'), 10L), Arguments.of("Space ' ' -> 32", Character.valueOf(' '), 32L));
    }

    private static Stream<Arguments> surrogateProvider() {
        return Stream.of(Arguments.of("High surrogate '\\uD800' -> 55296", Character.valueOf('\uD800'), 55296L), Arguments.of("Low surrogate '\\uDC00' -> 56320", Character.valueOf('\uDC00'), 56320L));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of("null source should throw NPE", null, NullPointerException.class), Arguments.of("String source should throw CCE", "A", ClassCastException.class), Arguments.of("Integer source should throw CCE", Integer.valueOf(123), ClassCastException.class), Arguments.of("Arbitrary Object source should throw CCE", new Object(), ClassCastException.class), Arguments.of("Byte source should throw CCE", Byte.valueOf((byte) 5), ClassCastException.class), Arguments.of("Short source should throw CCE", Short.valueOf((short) 10), ClassCastException.class), Arguments.of("Long source should throw CCE", Long.valueOf(123L), ClassCastException.class), Arguments.of("Float source should throw CCE", Float.valueOf(1.23f), ClassCastException.class), Arguments.of("Double source should throw CCE", Double.valueOf(4.56), ClassCastException.class), Arguments.of("Boolean source should throw CCE", Boolean.TRUE, ClassCastException.class), Arguments.of("char[] source should throw CCE", new char[] { 'a', 'b' }, ClassCastException.class));
    }

    @Test
    void toAtomicLong_WithCharacterObject_ReturnsCorrectAtomicLong() {
        // GIVEN
        // Unicode code point 65
        Character input = 'A';
        // WHEN
        AtomicLong result = CharacterConversions.toAtomicLong(input, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(65L, result.get(), "AtomicLong value should match the char code point");
    }

    @Test
    void toAtomicLong_WithCharPrimitiveAutoboxed_ReturnsCorrectAtomicLong() {
        // GIVEN
        // Unicode code point 90
        char input = 'Z';
        // WHEN
        AtomicLong result = CharacterConversions.toAtomicLong(input, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(90L, result.get());
    }

    @Test
    void toAtomicLong_WithNullInput_ThrowsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicLong(input, mockConverter), "Casting null to char should throw NullPointerException");
    }

    @Test
    void toAtomicLong_WithNonCharacterObject_ThrowsClassCastException() {
        // GIVEN
        Object input = Integer.valueOf(123);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicLong(input, mockConverter), "Casting a non‑Character object to char should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Normal conversions (including non‑ASCII and max char value)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalConversionProvider")
    void toAtomicLong_NormalConversions(String description, Character input, long expected) {
        // WHEN
        AtomicLong result = CharacterConversions.toAtomicLong(input, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), description);
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Zero and control characters
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("zeroAndControlProvider")
    void toAtomicLong_ZeroAndControlCharacters(String description, Character input, long expected) {
        AtomicLong result = CharacterConversions.toAtomicLong(input, mockConverter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Surrogate characters
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("surrogateProvider")
    void toAtomicLong_SurrogateCharacters(String description, Character input, long expected) {
        AtomicLong result = CharacterConversions.toAtomicLong(input, mockConverter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Exception cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionProvider")
    void toAtomicLong_ExceptionScenarios(String description, Object input, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> CharacterConversions.toAtomicLong(input, mockConverter), description);
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Non‑null converter argument (must not be used)
     * ------------------------------------------------------------- */
    @Test
    void toAtomicLong_NonNullConverter_IsIgnored() {
        // GIVEN
        // 90
        Character input = 'Z';
        // The real Converter class is final and requires a ConverterOptions instance.
        // We provide an anonymous concrete subclass of the abstract ConverterOptions.
        Converter nonNullConverter = new Converter(new ConverterOptions() {
        });
        // WHEN
        AtomicLong result = CharacterConversions.toAtomicLong(input, nonNullConverter);
        // THEN
        assertNotNull(result);
        assertEquals(90L, result.get(), "AtomicLong value must match the char code point");
        // No interaction verification is possible on a real instance, but the method does not use it.
    }
}