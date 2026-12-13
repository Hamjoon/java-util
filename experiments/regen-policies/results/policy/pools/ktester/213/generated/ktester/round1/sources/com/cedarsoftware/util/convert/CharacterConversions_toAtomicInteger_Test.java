package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicInteger_Test {

    @Mock
    private Converter // not used by the method but required for signature
    mockConverter;

    /**
     * Minimal stub implementation of {@link Converter}. The real
     * {@code Converter} class is not needed for these tests
     * because {@code CharacterConversions.toAtomicInteger} ignores it.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour required – this class exists solely to satisfy the method signature.
    }

    static Stream<Arguments> validCharacterProvider() {
        return Stream.of(// Regular character
        Arguments.of(Character.valueOf('A'), 65, "A valid Character is supplied (code point 65)"), // Control character \u0001
        Arguments.of(Character.valueOf('\u0001'), 1, "Control character '\\u0001' should yield value 1"), // Digit character '7' (ASCII 55)
        Arguments.of(Character.valueOf('7'), 55, "Digit character '7' should yield its ASCII code 55"));
    }

    static Stream<Arguments> edgeCharacterProvider() {
        return Stream.of(Arguments.of(Character.valueOf('\uFFFF'), 65535, "Maximum char value '\\uFFFF' should be 65535"), Arguments.of(Character.valueOf('\u0000'), 0, "Minimum char value '\\u0000' should be 0"), Arguments.of(Character.valueOf('\uD800'), 55296, "High‑surrogate '\\uD800' should be 55296"), Arguments.of(Character.valueOf('\uDC00'), 56320, "Low‑surrogate '\\uDC00' should be 56320"));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// null input – unboxing a null Character leads to NPE
        Arguments.of(null, NullPointerException.class, "null input should trigger NullPointerException"), // Integer wrapper
        Arguments.of(Integer.valueOf(65), ClassCastException.class, "Integer wrapper cannot be cast to char"), // String input
        Arguments.of("A", ClassCastException.class, "String is not a Character wrapper"), // Boolean input
        Arguments.of(Boolean.TRUE, ClassCastException.class, "Boolean cannot be cast to char"));
    }

    static Stream<Arguments> numericWrapperProvider() {
        return Stream.of(Arguments.of(Byte.valueOf((byte) 10), "Byte wrapper cannot be cast to char"), Arguments.of(Short.valueOf((short) 300), "Short wrapper cannot be cast to char"), Arguments.of(Long.valueOf(1000L), "Long wrapper cannot be cast to char"), Arguments.of(Float.valueOf(3.14f), "Float wrapper cannot be cast to char"), Arguments.of(Double.valueOf(2.718), "Double wrapper cannot be cast to char"));
    }

    @Test
    void toAtomicInteger_WithCharacter_ReturnsAtomicIntegerWithCorrectValue() {
        // GIVEN
        // Unicode value 65
        Character input = 'A';
        // WHEN
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(65, result.get(), "AtomicInteger should contain the char's int value");
    }

    @Test
    void toAtomicInteger_WithCharPrimitiveWrappedInCharacter_ReturnsAtomicInteger() {
        // GIVEN
        // Unicode value 122
        Character input = Character.valueOf('z');
        // WHEN
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, mockConverter);
        // THEN
        assertEquals(122, result.get(), "AtomicInteger should contain the char's int value");
    }

    @Test
    void toAtomicInteger_WithInvalidType_ThrowsClassCastException() {
        // GIVEN
        Object input = "not a char";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicInteger(input, mockConverter), "Casting a non‑character object should throw ClassCastException");
    }

    /**
     * VALID CHARACTER CONVERSIONS **
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validCharacterProvider")
    void toAtomicInteger_ValidCharacters(Object from, int expected, String description) {
        // WHEN
        AtomicInteger result = CharacterConversions.toAtomicInteger(from, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null for valid input");
        assertEquals(expected, result.get(), () -> "Expected AtomicInteger value " + expected + " for input: " + description);
    }

    /**
     * EDGE CHARACTER VALUES **
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCharacterProvider")
    void toAtomicInteger_EdgeCharacters(Object from, int expected, String description) {
        // WHEN
        AtomicInteger result = CharacterConversions.toAtomicInteger(from, mockConverter);
        // THEN
        assertEquals(expected, result.get(), () -> "Edge case failed for: " + description);
    }

    /**
     * INVALID OR UNEXPECTED INPUTS – EXPECT EXCEPTIONS **
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidInputProvider")
    void toAtomicInteger_InvalidInputs_Throws(Object from, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> CharacterConversions.toAtomicInteger(from, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    /**
     * CONVERTER PARAMETER HANDLING – CONVERTER IS IGNORED **
     */
    @Test
    void toAtomicInteger_WithNonNullConverter_IgnoresConverter() {
        // GIVEN
        // code point 90
        Character input = 'Z';
        // WHEN
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, mockConverter);
        // THEN
        assertEquals(90, result.get(), "Converter should be ignored; result must be based solely on the character value");
    }

    /**
     * NUMERIC WRAPPERS THAT SHOULD THROW CLASS_CAST_EXCEPTION **
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numericWrapperProvider")
    void toAtomicInteger_NumericWrappers_ThrowClassCastException(Object from, String description) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicInteger(from, mockConverter), () -> "Expected ClassCastException for: " + description);
    }
}