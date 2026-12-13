package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toShort_4_SBTest {

    @Test
    public void testToShort() {
        // Normal conversion: 'A' -> 65
        Character ch = 'A';
        short result = CharacterConversions.toShort(ch, null);
        assertEquals((short) 65, result);

        // Conversion where char value exceeds the positive range of short
        char bigChar = (char) 40000; // 0x9C40, which as a short becomes -25536
        short resultBig = CharacterConversions.toShort(bigChar, null);
        assertEquals((short) bigChar, resultBig); // verifies the truncation behavior

        // Passing a non‑character object should result in a ClassCastException
        try {
            CharacterConversions.toShort(Integer.valueOf(5), null);
            fail("Expected ClassCastException when converting a non‑character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
