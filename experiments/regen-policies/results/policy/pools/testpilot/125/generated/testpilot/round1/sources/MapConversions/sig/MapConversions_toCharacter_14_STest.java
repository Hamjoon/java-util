package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toCharacter(Object, Converter)}.
 */
public class MapConversions_toCharacter_14_STest {

    @Test
    public void testToCharacter() {
        // 1. Direct conversion from a Character instance
        Character result = MapConversions.toCharacter('A', null);
        assertEquals(Character.valueOf('A'), result);

        // 2. Direct conversion from a single‑character String
        result = MapConversions.toCharacter("Z", null);
        assertEquals(Character.valueOf('Z'), result);

        // 3. Direct conversion from a Number (int value is cast to char)
        result = MapConversions.toCharacter(66, null); // 66 == 'B'
        assertEquals(Character.valueOf('B'), result);

        // 4. Null source should yield null
        result = MapConversions.toCharacter(null, null);
        assertNull(result);

        // 5. Fallback to the supplied Converter when the source type is not handled directly
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Character.class)).thenReturn('Q');

        result = MapConversions.toCharacter(unknown, mockConverter);
        assertEquals(Character.valueOf('Q'), result);
        Mockito.verify(mockConverter).convert(unknown, Character.class);
    }
}
