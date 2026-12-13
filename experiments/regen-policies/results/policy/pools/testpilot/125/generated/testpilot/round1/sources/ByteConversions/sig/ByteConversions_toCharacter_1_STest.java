package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteConversions#toCharacter(Object, Converter)}.
 */
public class ByteConversions_toCharacter_1_STest {

    @Test
    public void testToCharacter() {
        // Create a mock Converter – it should never be invoked for the supported types.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct Character instance
        Character ch = ByteConversions.toCharacter('A', mockConverter);
        assertEquals("Character input should be returned unchanged", Character.valueOf('A'), ch);

        // 2. Byte value (65 -> 'A')
        ch = ByteConversions.toCharacter((byte) 65, mockConverter);
        assertEquals("Byte 65 should convert to 'A'", Character.valueOf('A'), ch);

        // 3. Integer value (66 -> 'B')
        ch = ByteConversions.toCharacter(Integer.valueOf(66), mockConverter);
        assertEquals("Integer 66 should convert to 'B'", Character.valueOf('B'), ch);

        // 4. String of length 1
        ch = ByteConversions.toCharacter("C", mockConverter);
        assertEquals("String \"C\" should convert to 'C'", Character.valueOf('C'), ch);

        // 5. Null input should return null
        ch = ByteConversions.toCharacter(null, mockConverter);
        assertNull("Null input should return null", ch);

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
