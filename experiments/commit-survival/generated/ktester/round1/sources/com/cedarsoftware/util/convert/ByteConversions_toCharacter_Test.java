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
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ByteConversions_toCharacter_Test {

    @Mock
    private Converter // not used by the method under test
    mockConverter;

    /**
     * Minimal stub implementation of {@link Converter}.
     * The {@link ByteConversions#toCharacter(Object, Converter)} method never
     * invokes any methods on the supplied converter, so no behaviour is needed.
     */
//     private static class DummyConverter extends Converter {

        // If Converter is abstract, the required abstract methods are implemented
        // with no‑op stubs.  The exact signatures depend on the library version;
        // providing generic implementations satisfies the compiler.
//         @Override
//         public boolean canConvert(Class<?> type) {
//             return false;
//         }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             return null;
//         }
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// group: valid conversion
        // 0x00
        // 0x01
        arguments((byte) 0, '\u0000'), // 0x41
        arguments((byte) 1, '\u0001'), // 0xFF
        arguments((byte) 65, 'A'), // 0x80
        arguments((byte) -1, '\uFFFF'), // 0x7F
        arguments((byte) -128, '\uFF80'), // 0x02
        arguments((byte) 127, '\u007F'), // 0x7E
        arguments((byte) 2, '\u0002'), // 0xFE
        arguments((byte) 126, '~'), arguments((byte) -2, '\uFFFE'));
    }

    @Test
    void toCharacter_givenPositiveByte_returnsCorrespondingCharacter() {
        // given
        Byte input = 65;
        // when
        Character result = ByteConversions.toCharacter(input, mockConverter);
        // then
        assertEquals('A', result);
    }

    @Test
    void toCharacter_givenNegativeByte_returnsCharacterWithSameBitPattern() {
        // given
        Byte input = -1;
        // when
        Character result = ByteConversions.toCharacter(input, mockConverter);
        // then
        assertEquals((char) 255, result);
    }

    @Test
    void toCharacter_givenNullInput_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ByteConversions.toCharacter(input, mockConverter));
    }

    @Test
    void toCharacter_givenNonByteInput_throwsClassCastException() {
        // given
        Object input = "not a byte";
        // when / then
        assertThrows(ClassCastException.class, () -> ByteConversions.toCharacter(input, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Valid conversions – parameterised test covering all byte → char
     *  mappings defined in the JSON test cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "Byte {0} should convert to Character {1}")
    @MethodSource("validConversionProvider")
    void toCharacter_validConversions(byte input, char expected) {
        // when
        Character result = ByteConversions.toCharacter(input, mockConverter);
        // then
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------
     *  Null input – the method should throw NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void toCharacter_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteConversions.toCharacter(null, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Invalid type – non‑Byte objects should cause ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void toCharacter_nonByteFrom_throwsClassCastException() {
        Object notAByte = "not a byte";
        assertThrows(ClassCastException.class, () -> ByteConversions.toCharacter(notAByte, mockConverter));
    }

    @Test
    void toCharacter_otherNumericType_throwsClassCastException() {
        Object shortValue = Short.valueOf((short) 5);
        assertThrows(ClassCastException.class, () -> ByteConversions.toCharacter(shortValue, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Converter argument – verify that a non‑null converter is ignored
     * -------------------------------------------------------------- */
    @Test
    void toCharacter_nonNullConverter_ignored() {
        // Using a mock converter – the method should ignore it completely.
        Converter dummy = Mockito.mock(Converter.class);
        Character result = ByteConversions.toCharacter((byte) 65, dummy);
        assertEquals('A', result);
    }

    /* --------------------------------------------------------------
     *  Converter side‑effects – a converter that throws on any call
     *  must still be ignored by the method.
     * -------------------------------------------------------------- */
    @Test
    void toCharacter_throwingConverter_ignored() {
        // A mock that throws on any interaction; the method never touches it.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        Character result = ByteConversions.toCharacter((byte) 65, throwingConverter);
        assertEquals('A', result);
    }
}