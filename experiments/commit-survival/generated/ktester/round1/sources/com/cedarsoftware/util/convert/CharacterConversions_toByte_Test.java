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

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toByte_Test {

    @Mock
    private Converter converter;

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(Arguments.of('A', (byte) 65), Arguments.of('\u00FF', (byte) -1));
    }

    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of('\u0000', (byte) 0), Arguments.of('\u007F', (byte) 127), Arguments.of('\u0080', (byte) -128), Arguments.of('\u0100', (byte) 0), Arguments.of('\u7FFF', (byte) -1), Arguments.of('\u8000', (byte) 0), Arguments.of('\uFFFF', (byte) -1));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(100), ClassCastException.class), Arguments.of(null, NullPointerException.class), Arguments.of("B", ClassCastException.class));
    }

    private static Stream<Arguments> nonCharacterTypesProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(123)), Arguments.of("string"), Arguments.of(Boolean.TRUE), Arguments.of(Long.valueOf(10L)), Arguments.of(new Object()));
    }

    @Test
    void toByte_WithCharacter_ReturnsCorrespondingByte() {
        // given
        Character input = 'A';
        // when
        byte result = CharacterConversions.toByte(input, converter);
        // then
        assertEquals((byte) 'A', result, "Byte value should match the char's numeric value");
    }

    @Test
    void toByte_WithZeroChar_ReturnsZeroByte() {
        // given
        Character input = '\0';
        // when
        byte result = CharacterConversions.toByte(input, converter);
        // then
        assertEquals((byte) 0, result, "Zero char should convert to zero byte");
    }

    @Test
    void toByte_WithNonCharacter_ThrowsClassCastException() {
        // given
        Integer input = 65;
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toByte(input, converter), "Casting a non‑Character should throw ClassCastException");
    }

    @Test
    void toByte_WithNull_ThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toByte(input, converter), "Passing null should result in NullPointerException");
    }

    @ParameterizedTest(name = "{index} => from=''{0}'', expectedByte={1}")
    @MethodSource("successfulConversionProvider")
    void toByte_SuccessfulConversion(Character from, byte expected) {
        byte result = CharacterConversions.toByte(from, converter);
        assertEquals(expected, result, () -> "Converting Character '" + from + "' should yield byte " + expected);
    }

    @ParameterizedTest(name = "{index} => from=''{0}'', expectedByte={1}")
    @MethodSource("boundaryValuesProvider")
    void toByte_BoundaryValues(Character from, byte expected) {
        byte result = CharacterConversions.toByte(from, converter);
        assertEquals(expected, result, () -> "Boundary char '\\u" + String.format("%04X", (int) from) + "' should convert to " + expected);
    }

    @ParameterizedTest(name = "{index} => from={0}, expectedException={1}")
    @MethodSource("exceptionCasesProvider")
    void toByte_ExceptionCases(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterConversions.toByte(from, converter), () -> "Passing " + (from == null ? "null" : from.getClass().getSimpleName()) + " should throw " + expectedException.getSimpleName());
    }

    @Test
    void toByte_ConverterParameterIgnored() {
        Character input = 'C';
        byte result = CharacterConversions.toByte(input, converter);
        assertEquals((byte) 67, result, "Converter argument is ignored; conversion of 'C' should still return 67");
    }

    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("nonCharacterTypesProvider")
    void toByte_NonCharacterTypesThrowClassCastException(Object from) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toByte(from, converter), () -> "Passing a " + from.getClass().getSimpleName() + " should result in ClassCastException");
    }
}
