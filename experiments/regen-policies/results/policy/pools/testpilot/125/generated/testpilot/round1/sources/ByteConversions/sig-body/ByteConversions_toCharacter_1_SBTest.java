package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteConversions_toCharacter_1_SBTest {

    @Test
    public void testToCharacter() {
        // Normal conversions from Byte to Character
        assertEquals(Character.valueOf('A'), ByteConversions.toCharacter(Byte.valueOf((byte) 65), null));
        assertEquals(Character.valueOf((char) 0), ByteConversions.toCharacter(Byte.valueOf((byte) 0), null));
        // Byte -1 (0xFF) should become char 0xFFFF (65535)
        assertEquals(Character.valueOf((char) 0xFFFF), ByteConversions.toCharacter(Byte.valueOf((byte) -1), null));

        // Passing a non‑Byte should result in a ClassCastException
        try {
            ByteConversions.toCharacter(Integer.valueOf(5), null);
            fail("Expected ClassCastException when converting non‑Byte object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
