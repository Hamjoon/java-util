package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteConversions_toCharacter_Test {

    /**
     * Mocked Converter – the method under test does not use it, but we provide it to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validByteProvider() {
        return Stream.of(// Zero byte
        Arguments.of(Byte.valueOf((byte) 0), null, '\u0000', "Zero byte should convert to the null character '\\u0000'"), // Positive ASCII 'A'
        Arguments.of(Byte.valueOf((byte) 65), null, 'A', "Positive byte 65 should convert to character 'A'"), // Maximum byte value (127)
        Arguments.of(Byte.valueOf(Byte.MAX_VALUE), null, '\u007F', "Maximum byte value 127 should convert to '\\u007F'"), // Minimum byte value (-128) sign‑extended to char 0xFF80
        Arguments.of(Byte.valueOf(Byte.MIN_VALUE), null, '\uFF80', "Minimum byte value -128 should convert to '\\uFF80'"), // Negative one (-1) => 0xFFFF
        Arguments.of(Byte.valueOf((byte) -1), null, '\uFFFF', "Negative one should convert to '\\uFFFF'"), // Negative two (-2) => 0xFFFE
        Arguments.of(Byte.valueOf((byte) -2), null, '\uFFFE', "Negative two should convert to '\\uFFFE'"), // Byte 100 => 'd'
        Arguments.of(Byte.valueOf((byte) 100), null, 'd', "Byte value 100 should convert to character 'd'"), // Byte -127 => 0xFF81
        Arguments.of(Byte.valueOf((byte) -127), null, '\uFF81', "Byte -127 should convert to '\\uFF81'"), // Byte 126 => '~'
        Arguments.of(Byte.valueOf((byte) 126), null, '~', "Byte value 126 should convert to character '~'"), // Non‑null Converter (mock) – should be ignored
        Arguments.of(Byte.valueOf((byte) 1), mock(Converter.class), '\u0001', "Even with a non‑null Converter, conversion should succeed"));
    }

    private static Stream<Arguments> nonByteProvider() {
        return Stream.of(Arguments.of("string", "String instance (not a Byte)"), Arguments.of(Integer.valueOf(10), "Integer instance (not a Byte)"));
    }

    @Test
    void toCharacter_WithPositiveByte_ReturnsCorrespondingCharacter() {
        // given
        // ASCII 'A'
        Byte source = Byte.valueOf((byte) 65);
        // when
        Character result = ByteConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('A', result.charValue(), "Byte value 65 should be converted to character 'A'");
    }

    @Test
    void toCharacter_WithZeroByte_ReturnsNullCharacter() {
        // given
        Byte source = Byte.valueOf((byte) 0);
        // when
        Character result = ByteConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('\u0000', result.charValue(), "Byte value 0 should be converted to the null character");
    }

    @Test
    void toCharacter_WithNegativeByte_ReturnsCorrespondingCharacter() {
        // given
        // 0xFF => char 65535
        Byte source = Byte.valueOf((byte) -1);
        // when
        Character result = ByteConversions.toCharacter(source, mockConverter);
        // then
        assertEquals((char) 0xFF, result.charValue(), "Byte value -1 should be converted to character 0xFF");
    }

    @Test
    void toCharacter_WithNullSource_ThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ByteConversions.toCharacter(source, mockConverter), "Passing null as the source should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Valid conversions – parameterized to cover many byte values.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validByteProvider")
    void toCharacter_ValidByte_ReturnsExpectedCharacter(Byte from, Converter converter, char expected, String description) {
        // when
        Character result = ByteConversions.toCharacter(from, converter);
        // then
        assertNotNull(result, "Result should never be null for a valid byte");
        assertEquals(expected, result.charValue(), () -> "Conversion failed for byte " + from + ": " + description);
    }

    /* --------------------------------------------------------------
     *  Invalid / exceptional inputs.
     * -------------------------------------------------------------- */
    @Test
    void toCharacter_NullSource_ThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ByteConversions.toCharacter(source, mockConverter), "Passing null as the source should result in NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("nonByteProvider")
    void toCharacter_NonByteSource_ThrowsClassCastException(Object from, String description) {
        // when / then
        assertThrows(ClassCastException.class, () -> ByteConversions.toCharacter(from, null), () -> "Expected ClassCastException for: " + description);
    }

    /* --------------------------------------------------------------
     *  Converter side‑effects ignored.
     * -------------------------------------------------------------- */
    @Test
    void toCharacter_ConverterThrowsButIsIgnored_ReturnsCorrectCharacter() {
        // given: a mock Converter that throws on any interaction
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // 42 => '*'
        Byte source = Byte.valueOf((byte) 42);
        // when
        Character result = ByteConversions.toCharacter(source, throwingConverter);
        // then
        assertEquals('*', result.charValue(), "Even when the Converter throws, the method should ignore it and return '*'");
    }
}
