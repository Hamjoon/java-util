package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toByte_3_SBTest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal conversion from a Character within byte range
        assertEquals((byte) 65, CharacterConversions.toByte(Character.valueOf('A'), mockConverter));

        // Act & Assert – conversion where the char value exceeds the signed byte range (overflow)
        char overflowChar = '\u0100'; // 256 decimal, low‑order byte should be 0
        assertEquals((byte) 0, CharacterConversions.toByte(overflowChar, mockConverter));

        // Act & Assert – passing an incompatible type should result in a ClassCastException
        try {
            CharacterConversions.toByte("B", mockConverter);
            fail("Expected ClassCastException when converting a non‑character object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
