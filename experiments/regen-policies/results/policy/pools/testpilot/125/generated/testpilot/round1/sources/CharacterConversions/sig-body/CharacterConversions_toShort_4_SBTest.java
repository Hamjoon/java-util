package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toShort_4_SBTest {

    @Test
    public void testToShort() {
        // Normal conversion from Character to short
        Character ch = 'A'; // Unicode code point 65
        short result = CharacterConversions.toShort(ch, null);
        assertEquals((short) 65, result);

        // Conversion of a character with a value > 127 to ensure proper casting
        Character ch2 = '\u00FF'; // 255
        short result2 = CharacterConversions.toShort(ch2, null);
        assertEquals((short) 255, result2);

        // Verify that a non‑Character object causes a ClassCastException
        Object notAChar = Integer.valueOf(123);
        try {
            CharacterConversions.toShort(notAChar, null);
            fail("Expected ClassCastException when converting a non‑Character object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
