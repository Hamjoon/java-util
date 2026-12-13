package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteConversions#toCharacter(Object, Converter)}.
 */
public class ByteConversions_toCharacter_1_STest {

    /**
     * Verify that the supported source types are correctly converted to {@link Character}
     * and that the supplied {@link Converter} is never invoked.
     */
    @Test
    public void testToCharacterSupportedTypes() {
        // Create a mock Converter – it should never be invoked for the supported types.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Byte value (65 -> 'A')
        Character ch = ByteConversions.toCharacter((byte) 65, mockConverter);
        assertEquals("Byte 65 should convert to 'A'", Character.valueOf('A'), ch);

        // 2. Short value (66 -> 'B')
        ch = ByteConversions.toCharacter(Short.valueOf((short) 66), mockConverter);
        assertEquals("Short 66 should convert to 'B'", Character.valueOf('B'), ch);

        // 3. Integer value (67 -> 'C')
        ch = ByteConversions.toCharacter(Integer.valueOf(67), mockConverter);
        assertEquals("Integer 67 should convert to 'C'", Character.valueOf('C'), ch);

        // 4. Long value (68 -> 'D')
        ch = ByteConversions.toCharacter(Long.valueOf(68L), mockConverter);
        assertEquals("Long 68 should convert to 'D'", Character.valueOf('D'), ch);

        // 5. Float value (69 -> 'E')
        ch = ByteConversions.toCharacter(Float.valueOf(69f), mockConverter);
        assertEquals("Float 69 should convert to 'E'", Character.valueOf('E'), ch);

        // 6. Double value (70 -> 'F')
        ch = ByteConversions.toCharacter(Double.valueOf(70d), mockConverter);
        assertEquals("Double 70 should convert to 'F'", Character.valueOf('F'), ch);

        // 7. String of length 1
        ch = ByteConversions.toCharacter("G", mockConverter);
        assertEquals("String \"G\" should convert to 'G'", Character.valueOf('G'), ch);

        // 8. Null input should return null
        ch = ByteConversions.toCharacter(null, mockConverter);
        assertNull("Null input should return null", ch);

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that passing a {@link Character} (which is not a supported source type)
     * results in a {@link ClassCastException}. The method is expected to attempt a cast
     * to {@link Byte} for numeric conversion, which fails for a {@link Character}.
     */
    @Test(expected = ClassCastException.class)
    public void testToCharacterUnsupportedCharacterThrows() {
        Converter mockConverter = Mockito.mock(Converter.class);
        // This call should throw a ClassCastException because the implementation
        // tries to cast the argument to Byte (or another numeric type) before
        // handling it.
        ByteConversions.toCharacter('Z', mockConverter);
    }
}
