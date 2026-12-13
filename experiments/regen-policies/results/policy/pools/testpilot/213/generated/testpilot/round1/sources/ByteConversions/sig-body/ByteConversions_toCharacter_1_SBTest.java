package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteConversions_toCharacter_1_SBTest {

    @Test
    public void testToCharacter() {
        // Normal conversion using a Byte value
        Byte byteValue = Byte.valueOf((byte) 65); // ASCII 'A'
        Character result = ByteConversions.toCharacter(byteValue, null);
        assertEquals(Character.valueOf('A'), result);

        // Conversion with a mocked Converter (the method ignores the converter)
        Converter mockConverter = Mockito.mock(Converter.class);
        result = ByteConversions.toCharacter(byteValue, mockConverter);
        assertEquals(Character.valueOf('A'), result);

        // Verify that a non‑Byte argument causes a ClassCastException
        try {
            ByteConversions.toCharacter("not a byte", null);
            fail("Expected ClassCastException when passing a non‑Byte object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
