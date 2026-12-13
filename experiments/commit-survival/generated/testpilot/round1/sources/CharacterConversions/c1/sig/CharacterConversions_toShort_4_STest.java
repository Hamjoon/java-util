package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toShort_4_STest {

    @Test
    public void testToShort() {
        // Direct Character conversion – the char value should be cast to short
        assertEquals((short) 'A', CharacterConversions.toShort('A', null));
        assertEquals((short) 0, CharacterConversions.toShort('\0', null));

        // String conversion – numeric string should be parsed as short
        assertEquals((short) 123, CharacterConversions.toShort("123", null));
        assertEquals((short) -45, CharacterConversions.toShort("-45", null));

        // Number conversion – any Number should be converted via shortValue()
        assertEquals((short) 200, CharacterConversions.toShort(Integer.valueOf(200), null));
        assertEquals((short) -32768, CharacterConversions.toShort(Short.MIN_VALUE, null));
        assertEquals((short) 12, CharacterConversions.toShort(Double.valueOf(12.34), null));

        // Null handling – according to the implementation a null source yields 0
        assertEquals((short) 0, CharacterConversions.toShort(null, null));
    }
}
