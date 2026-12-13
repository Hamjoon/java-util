package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toCharacter(Object, Converter)}.
 */
public class MapConversions_toCharacter_14_STest {

    @Test
    public void testToCharacter() {
        // 1. Direct conversion from a Character instance wrapped in a Map
        Map<String, Object> map = new HashMap<>();
        map.put("value", 'A');
        Character result = MapConversions.toCharacter(map, null);
        assertEquals(Character.valueOf('A'), result);

        // 2. Direct conversion from a single‑character String wrapped in a Map
        map.clear();
        map.put("value", "Z");
        result = MapConversions.toCharacter(map, null);
        assertEquals(Character.valueOf('Z'), result);

        // 3. Direct conversion from a Number (int value is cast to char) wrapped in a Map
        map.clear();
        map.put("value", 66); // 66 == 'B'
        result = MapConversions.toCharacter(map, null);
        assertEquals(Character.valueOf('B'), result);

        // 4. Null source should yield null
        result = MapConversions.toCharacter(null, null);
        assertNull(result);

        // 5. Fallback to the supplied Converter when the source Map does not contain a
        //    recognizable value
        Map<String, Object> unknownMap = new HashMap<>(); // empty map – no "value" entry
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknownMap, Character.class)).thenReturn('Q');

        result = MapConversions.toCharacter(unknownMap, mockConverter);
        assertEquals(Character.valueOf('Q'), result);
        Mockito.verify(mockConverter).convert(unknownMap, Character.class);
    }
}
