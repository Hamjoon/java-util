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

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toByte_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    mockConverter;

    private static Stream<Arguments> validCharacterConversions() {
        return Stream.of(// regular ASCII
        Arguments.of('A', (byte) 65), // 0xFF → -1 (signed byte overflow)
        Arguments.of('\u00FF', (byte) -1), // null character
        Arguments.of('\u0000', (byte) 0), // 0x80 → -128
        Arguments.of('\u0080', (byte) -128), // 0x0100 → 0 (wrap‑around)
        Arguments.of('\u0100', (byte) 0), // maximum positive char 0x7FFF → 0xFF → -1
        Arguments.of('\u7FFF', (byte) -1), // 0xFFFE → 0xFE → -2
        Arguments.of('\uFFFE', (byte) -2), // 0xFFFF → 0xFF → -1
        Arguments.of('\uFFFF', (byte) -1), // Character object containing 'C'
        Arguments.of('C', (byte) 67), // Character object containing 'B' with a non‑null converter (ignored)
        Arguments.of('B', (byte) 66), // Character object containing 'D' with a throwing converter (ignored)
        Arguments.of('D', (byte) 68));
    }

    private static Stream<Arguments> invalidSourceTypes() {
        return Stream.of(// Integer (autoboxed) – not a Character
        Arguments.of(Integer.valueOf(65), "Integer 65"), // String – cannot be cast to char
        Arguments.of("A", "String \"A\""), // java.lang.Byte instance
        Arguments.of(Byte.valueOf((byte) 1), "Byte instance"), // java.lang.Short instance
        Arguments.of(Short.valueOf((short) 2), "Short instance"), // java.lang.Long instance
        Arguments.of(Long.valueOf(3L), "Long instance"), // java.lang.Float instance
        Arguments.of(Float.valueOf(4.5f), "Float instance"), // java.lang.Double instance
        Arguments.of(Double.valueOf(5.5), "Double instance"), // java.lang.Boolean instance
        Arguments.of(Boolean.TRUE, "Boolean instance"), // char[] array
        Arguments.of(new char[] { 'a', 'b' }, "char[] array"), // Object[] array
        Arguments.of(new Object[] { 1, 2, 3 }, "Object[] array"), // Custom user‑defined object
        Arguments.of(new Object() {

            @Override
            public String toString() {
                return "custom object";
            }
        }, "custom user‑defined object"));
    }

    @Test
    @DisplayName("toByte returns the byte value of a Character within byte range")
    void testToByteWithCharacterWithinByteRange() {
        // 'A' = 65, fits in a signed byte
        Character from = 'A';
        byte result = CharacterConversions.toByte(from, mockConverter);
        assertEquals((byte) 65, result, "Byte conversion of 'A' should be 65");
    }

    @Test
    @DisplayName("toByte truncates high-order bits when Character exceeds byte range")
    void testToByteWithCharacterOutsideByteRangeTruncates() {
        // 0x1234 = 4660 decimal; low‑order byte is 0x34 = 52
        Character from = (char) 0x1234;
        byte result = CharacterConversions.toByte(from, mockConverter);
        assertEquals((byte) 0x34, result, "Byte conversion should truncate to low‑order 8 bits");
    }

    @Test
    @DisplayName("toByte throws ClassCastException for non‑Character input")
    void testToByteWithNonCharacterThrowsClassCastException() {
        // Not a Character
        Integer from = 123;
        assertThrows(ClassCastException.class, () -> CharacterConversions.toByte(from, mockConverter), "Converting a non‑Character should throw ClassCastException");
    }

    @Test
    @DisplayName("toByte throws NullPointerException when source is null")
    void testToByteWithNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharacterConversions.toByte(null, mockConverter), "Converting null should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
    @MethodSource("validCharacterConversions")
    @DisplayName("Valid character conversions (including overflow handling)")
    void testValidCharacterConversions(Character from, byte expected) {
        byte result = CharacterConversions.toByte(from, mockConverter);
        assertEquals(expected, result, () -> String.format("Conversion of character '\\u%04x' should be %d", (int) from, expected));
    }

    @ParameterizedTest(name = "[{index}] from={0} (type={1})")
    @MethodSource("invalidSourceTypes")
    @DisplayName("Invalid source types cause ClassCastException")
    void testInvalidSourceTypes(Object from, String description) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toByte(from, mockConverter), () -> "Expected ClassCastException for " + description);
    }

    @Test
    @DisplayName("Null source with null converter throws NullPointerException")
    void testNullSourceWithNullConverter() {
        assertThrows(NullPointerException.class, () -> CharacterConversions.toByte(null, null), "Converting null source should throw NullPointerException");
    }

    @Test
    @DisplayName("Null source with non‑null converter throws NullPointerException")
    void testNullSourceWithNonNullConverter() {
        assertThrows(NullPointerException.class, () -> CharacterConversions.toByte(null, mockConverter), "Converting null source should throw NullPointerException even when converter is non‑null");
    }

    @Test
    @DisplayName("Method ignores a non‑null Converter instance")
    void testConverterIsIgnoredWhenNonNull() {
        // Using the same character as in a valid test; result must be unchanged.
        byte result = CharacterConversions.toByte('B', mockConverter);
        assertEquals((byte) 66, result, "Converter should be ignored; result must be 66");
    }

    @Test
    @DisplayName("Method ignores a Converter that would throw if invoked")
    void testThrowingConverterIsIgnored() {
        // Create a mock that throws on any interaction.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        byte result = CharacterConversions.toByte('D', throwingConverter);
        assertEquals((byte) 68, result, "Even a throwing converter must be ignored; result should be 68");
    }
}
