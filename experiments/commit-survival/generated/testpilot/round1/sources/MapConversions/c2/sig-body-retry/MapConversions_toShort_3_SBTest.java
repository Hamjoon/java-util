package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class MapConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // Create a mock Converter that knows how to turn a String into a Short
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("123"), Mockito.eq(Short.class)))
               .thenReturn((short) 123);

        // 1. Converting a String wrapped in a map using the mock Converter
        CompactLinkedMap mapWithString = new CompactLinkedMap();
        mapWithString.put("value", "123");
        Short fromString = MapConversions.toShort(mapWithString, mockConverter);
        assertEquals(Short.valueOf((short) 123), fromString);

        // 2. Converting a Short value wrapped in a map (no conversion should be performed)
        CompactLinkedMap mapWithShort = new CompactLinkedMap();
        Short original = Short.valueOf((short) 7);
        mapWithShort.put("value", original);
        Short fromShort = MapConversions.toShort(mapWithShort, mockConverter);
        // The method returns the Short instance stored in the map; it may be the same instance
        assertEquals(original, fromShort);

        // 3. Converting a null reference should yield null
        assertNull(MapConversions.toShort(null, mockConverter));

        // 4. Converting a map that contains a Short under the key "value"
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("value", Short.valueOf((short) 42));
        Short fromMap = MapConversions.toShort(map, mockConverter);
        assertEquals(Short.valueOf((short) 42), fromMap);
    }
}
