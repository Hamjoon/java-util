package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteConversions_toCharacter_1_SBTest {

    @Test
    public void testToCharacter() {
        // Normal conversions
        Byte b1 = (byte) 65; // 'A'
        assertEquals(Character.valueOf('A'), ByteConversions.toCharacter(b1, null));

        Byte b2 = (byte) -1; // 0xFF -> char 0xFFFF
        assertEquals(Character.valueOf((char) -1), ByteConversions.toCharacter(b2, null));

        Byte b3 = (byte) 0;
        assertEquals(Character.valueOf('\0'), ByteConversions.toCharacter(b3, null));

        Byte b4 = (byte) 127;
        assertEquals(Character.valueOf((char) 127), ByteConversions.toCharacter(b4, null));

        Byte b5 = (byte) -128;
        assertEquals(Character.valueOf((char) -128), ByteConversions.toCharacter(b5, null));

        // Converter argument is ignored – use a mock to prove it doesn't affect the result
        Converter mockConverter = Mockito.mock(Converter.class);
        Byte b6 = (byte) 66; // 'B'
        assertEquals(Character.valueOf('B'), ByteConversions.toCharacter(b6, mockConverter));

        // Invalid input should result in a ClassCastException
        try {
            ByteConversions.toCharacter("not a byte", null);
            fail("Expected ClassCastException for non‑Byte input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
