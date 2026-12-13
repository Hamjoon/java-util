package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ByteConversions_toCharacter_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // A mock is enough – the method under test never calls any Converter methods.
        converter = Mockito.mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Supplies test data for {@link #toCharacter_validConversions(Byte, char, Converter)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> validConversionProvider() {
        // A mock Converter – the method under test should ignore it.
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(// (byte)0 → '\u0000'  (null converter)
        arguments(Byte.valueOf((byte) 0), '\u0000', null), // (byte)65 → 'A'      (null converter)
        arguments(Byte.valueOf((byte) 65), 'A', null), // (byte)-1 → '\uFFFF' (null converter) – sign‑extended
        arguments(Byte.valueOf((byte) -1), '\uFFFF', null), // (byte)127 → '\u007F' (null converter)
        arguments(Byte.valueOf((byte) 127), '\u007F', null), // (byte)-128 → '\uFF80' (null converter)
        arguments(Byte.valueOf((byte) -128), '\uFF80', null), // (byte)42 → '*'      (mock converter, should be ignored)
        arguments(Byte.valueOf((byte) 42), '*', mockConverter), // (byte)1 → '\u0001'  (null converter)
        arguments(Byte.valueOf((byte) 1), '\u0001', null), // (byte)-64 → '\uFFC0' (null converter)
        arguments(Byte.valueOf((byte) -64), '\uFFC0', null), // (byte)100 → 'd'     (mock converter, should be ignored)
        arguments(Byte.valueOf((byte) 100), 'd', mockConverter), // (byte)55 → '7'      (null converter)
        arguments(Byte.valueOf((byte) 55), '7', null), // (byte)-30 → '\uFFE2' (null converter)
        arguments(Byte.valueOf((byte) -30), '\uFFE2', null));
    }

    @Test
    void toCharacter_positiveByte_returnsCorrespondingChar() {
        // ASCII 'A'
        Byte input = 65;
        Character result = ByteConversions.toCharacter(input, converter);
        assertEquals('A', result);
    }

    @Test
    void toCharacter_zeroByte_returnsNullChar() {
        Byte input = 0;
        Character result = ByteConversions.toCharacter(input, converter);
        assertEquals('\u0000', result);
    }

    @Test
    void toCharacter_negativeByte_returnsCharWithSignExtension() {
        // 0xFF -> char 0xFFFF
        Byte input = -1;
        Character result = ByteConversions.toCharacter(input, converter);
        assertEquals('\uFFFF', result);
    }

    @Test
    void toCharacter_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteConversions.toCharacter(null, converter), "Passing null as the 'from' argument must throw NPE");
    }

    @Test
    void toCharacter_nonByteInput_throwsClassCastException() {
        // Integer is not a Byte – should cause a ClassCastException during the cast.
        assertThrows(ClassCastException.class, () -> ByteConversions.toCharacter(Integer.valueOf(5), converter), "Non‑Byte input must trigger ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized tests for all valid byte‑to‑character conversions.
     *  The expected characters are derived from the actual Java casting rules:
     *  sign‑extension of the byte to int, then truncation to the low 16 bits.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, expected=''{1}'' (converter={2})")
    @MethodSource("validConversionProvider")
    void toCharacter_validConversions(Byte from, char expected, Converter suppliedConverter) {
        // Act
        Character result = ByteConversions.toCharacter(from, suppliedConverter);
        // Assert
        assertEquals(expected, result, () -> String.format("Byte %d should convert to char '\\u%04X'", from, (int) expected));
    }

    @Test
    void toCharacter_stringInput_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> ByteConversions.toCharacter("string", converter), "String input must trigger ClassCastException");
    }

    /* --------------------------------------------------------------------- *
     *  Converter side‑effect verification.
     *
     *  The method under test must never invoke any method on the supplied
     *  Converter. We use a Mockito mock that throws on any interaction and
     *  verify that no interactions occurred.
     * --------------------------------------------------------------------- */
    @Test
    void toCharacter_ignoresThrowingConverter() {
        // A mock that throws if any method is called.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // 55 → '7'
        Byte input = Byte.valueOf((byte) 55);
        Character result = assertDoesNotThrow(() -> ByteConversions.toCharacter(input, throwingConverter), "Method should not propagate exception from unused converter");
        assertEquals('7', result);
        // Verify that the mock was never interacted with.
        Mockito.verifyNoInteractions(throwingConverter);
    }

    @Test
    void toCharacter_ignoresRecordingConverter() {
        // A default Mockito mock that records interactions.
        Converter recordingConverter = Mockito.mock(Converter.class);
        // -30 → '\uFFE2'
        Byte input = Byte.valueOf((byte) -30);
        Character result = ByteConversions.toCharacter(input, recordingConverter);
        assertEquals('\uFFE2', result);
        // Ensure the converter was never called.
        Mockito.verifyNoInteractions(recordingConverter);
    }
}
