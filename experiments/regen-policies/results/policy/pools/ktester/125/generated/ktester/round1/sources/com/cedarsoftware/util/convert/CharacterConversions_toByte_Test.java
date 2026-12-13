package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toByte_Test {

    /**
     * A shared {@link Converter} instance – it is not used by the method under test but must be supplied.
     */
    private static Converter converter;

    /**
     * A mock {@link Converter} used to prove that the argument is ignored.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter is not used by the conversion logic; a mock is sufficient.
        converter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> validCharProvider() {
        return Stream.of(// Normal ASCII character within byte range
        Arguments.of('A', (byte) 65), // Unicode 200 → overflow to -56
        Arguments.of('\u00C8', (byte) -56), // Maximum char value 0xFFFF → 255 → -1
        Arguments.of('\uFFFF', (byte) -1), // Boundary values
        Arguments.of('\u0000', (byte) 0), Arguments.of('\u007F', (byte) 127), // 128 → -128
        Arguments.of('\u0080', (byte) -128), // 255 → -1
        Arguments.of('\u00FF', (byte) -1), // 256 → 0
        Arguments.of('\u0100', (byte) 0));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Primitive wrapper types
        Arguments.of(Integer.valueOf(5), ClassCastException.class), Arguments.of(Short.valueOf((short) 5), ClassCastException.class), Arguments.of(Byte.valueOf((byte) 5), ClassCastException.class), Arguments.of(Boolean.TRUE, ClassCastException.class), Arguments.of(Double.valueOf(5.0), ClassCastException.class), Arguments.of(Float.valueOf(5.0f), ClassCastException.class), Arguments.of(Long.valueOf(5L), ClassCastException.class), // Big numbers and atomic types
        Arguments.of(new java.math.BigInteger("5"), ClassCastException.class), Arguments.of(new java.math.BigDecimal("5"), ClassCastException.class), Arguments.of(new java.util.concurrent.atomic.AtomicInteger(5), ClassCastException.class), Arguments.of(new java.util.concurrent.atomic.AtomicBoolean(true), ClassCastException.class), // Miscellaneous types
        // String
        Arguments.of("A", ClassCastException.class), // Plain Object
        Arguments.of(new Object(), ClassCastException.class), // Character array
        Arguments.of(new Character[] { 'A' }, ClassCastException.class));
    }

    @Test
    void toByte_withCharacterWithinByteRange_returnsCorrectByte() {
        // 'A' = 65, which fits in a signed byte.
        Character input = 'A';
        byte expected = 65;
        byte actual = CharacterConversions.toByte(input, converter);
        assertEquals(expected, actual, "Byte value should match the character code point when within range");
    }

    @Test
    void toByte_withCharacterOutsideByteRange_wrapsAccordingToTwoComplement() {
        // '\u00FF' = 255. Casting to byte yields -1 (255 - 256).
        Character input = '\u00FF';
        // which is -1
        byte expected = (byte) 255;
        byte actual = CharacterConversions.toByte(input, converter);
        assertEquals(expected, actual, "Byte value should wrap according to two‑complement arithmetic");
    }

    @Test
    void toByte_withNonCharacterObject_throwsClassCastException() {
        // An Integer cannot be cast to char; expect ClassCastException.
        Integer input = 123;
        assertThrows(ClassCastException.class, () -> CharacterConversions.toByte(input, converter), "Converting a non‑Character should result in ClassCastException");
    }

    @Test
    void toByte_withNull_throwsNullPointerException() {
        // Null cannot be cast to char; expect NullPointerException.
        assertThrows(NullPointerException.class, () -> CharacterConversions.toByte(null, converter), "Converting null should result in NullPointerException");
    }

    /**
     * Parameterized test for all valid character‑to‑byte scenarios.
     * The expected byte value is computed using Java's two‑complement casting rules.
     */
    @ParameterizedTest(name = "{index}: char={0} → byte={1}")
    @MethodSource("validCharProvider")
    void toByte_validCharacters(Character input, byte expected) {
        // The converter argument is deliberately passed as {@code null} because the method ignores it.
        byte actual = CharacterConversions.toByte(input, null);
        assertEquals(expected, actual, () -> "Casting char '" + input + "' (code point " + (int) input + ") should yield byte " + expected);
    }

    @Test
    void toByte_converterArgumentIsIgnored() {
        // Even with a non‑null (mocked) Converter, the conversion result must be the same.
        Character input = 'Z';
        byte expected = 90;
        byte actual = CharacterConversions.toByte(input, mockConverter);
        assertEquals(expected, actual, "Method should ignore the Converter argument and correctly convert 'Z' to byte 90");
    }

    /**
     * Parameterized test that verifies the method throws the correct exception
     * for a variety of unsupported input types.
     */
    @ParameterizedTest(name = "{index}: from={0} → throws {1}")
    @MethodSource("invalidInputProvider")
    void toByte_invalidInputs(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterConversions.toByte(input, null), () -> "Converting " + (input == null ? "null" : input.getClass().getSimpleName()) + " should throw " + expectedException.getSimpleName());
    }

    @Test
    void toByte_nullInput_throwsNullPointerException() {
        // Null cannot be cast to char; expect NullPointerException.
        assertThrows(NullPointerException.class, () -> CharacterConversions.toByte(null, null), "Converting null should result in NullPointerException");
    }
}
