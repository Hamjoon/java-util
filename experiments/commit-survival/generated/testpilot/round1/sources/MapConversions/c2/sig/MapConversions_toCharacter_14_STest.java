package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toCharacter_14_STest {

    @Test
    public void testToCharacter() {
        // Create a dummy Converter – it is not used by the current implementation,
        // but the method signature requires a non‑null instance.
        Converter dummyConverter = org.mockito.Mockito.mock(Converter.class);

        // 1. Direct Character instance should be returned unchanged.
        Character ch = 'x';
        assertSame("Character should be returned unchanged", ch,
                MapConversions.toCharacter(ch, dummyConverter));

        // 2. Single‑character String should be converted to the corresponding Character.
        assertEquals("String \"A\" should convert to Character 'A'",
                Character.valueOf('A'),
                MapConversions.toCharacter("A", dummyConverter));

        // 3. Numeric value (Integer) should be cast to a char using its Unicode code point.
        //    65 is the code point for 'A'.
        assertEquals("Integer 65 should convert to Character 'A'",
                Character.valueOf('A'),
                MapConversions.toCharacter(Integer.valueOf(65), dummyConverter));

        // 4. Numeric value (Long) should also be cast correctly.
        assertEquals("Long 97 should convert to Character 'a'",
                Character.valueOf('a'),
                MapConversions.toCharacter(Long.valueOf(97L), dummyConverter));

        // 5. Null input should result in null output (no conversion performed).
        assertNull("Null input should return null",
                MapConversions.toCharacter(null, dummyConverter));
    }
}
