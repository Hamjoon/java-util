package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toShort_4_STest {

    @Test
    public void testToShort() {
        // Direct Character conversion – the char value should be cast to short
        assertEquals((short) 'A', CharacterConversions.toShort('A', null));
        assertEquals((short) '\0', CharacterConversions.toShort('\0', null));

        // Character representing a digit – should be converted to its Unicode value (e.g., '1' -> 49)
        assertEquals((short) '1', CharacterConversions.toShort('1', null));

        // Null handling – according to the implementation a null source yields 0
        assertEquals((short) 0, CharacterConversions.toShort(null, null));
    }
}
