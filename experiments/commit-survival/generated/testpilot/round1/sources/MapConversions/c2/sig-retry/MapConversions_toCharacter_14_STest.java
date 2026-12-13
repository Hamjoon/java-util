package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toCharacter_14_STest {

    @Test
    public void testToCharacter() {
        // Create a dummy Converter – it is not used by the current implementation,
        // but the method signature requires a non‑null instance.
        Converter dummyConverter = Mockito.mock(Converter.class);

        // 1. Direct Character instance wrapped in a map should be returned unchanged.
        Map<String, Object> mapChar = new HashMap<>();
        mapChar.put("value", 'x');
        assertSame("Character should be returned unchanged when wrapped in a map",
                Character.valueOf('x'),
                MapConversions.toCharacter(mapChar, dummyConverter));

        // 2. Single‑character String wrapped in a map should be converted to the corresponding Character.
        Map<String, Object> mapString = new HashMap<>();
        mapString.put("value", "A");
        assertEquals("String \"A\" should convert to Character 'A'",
                Character.valueOf('A'),
                MapConversions.toCharacter(mapString, dummyConverter));

        // 3. Numeric value (Integer) wrapped in a map should be cast to a char using its Unicode code point.
        //    65 is the code point for 'A'.
        Map<String, Object> mapInt = new HashMap<>();
        mapInt.put("value", Integer.valueOf(65));
        assertEquals("Integer 65 should convert to Character 'A'",
                Character.valueOf('A'),
                MapConversions.toCharacter(mapInt, dummyConverter));

        // 4. Numeric value (Long) wrapped in a map should also be cast correctly.
        Map<String, Object> mapLong = new HashMap<>();
        mapLong.put("value", Long.valueOf(97L));
        assertEquals("Long 97 should convert to Character 'a'",
                Character.valueOf('a'),
                MapConversions.toCharacter(mapLong, dummyConverter));

        // 5. Null input (null map) should result in null output (no conversion performed).
        assertNull("Null input should return null",
                MapConversions.toCharacter(null, dummyConverter));
    }
}
