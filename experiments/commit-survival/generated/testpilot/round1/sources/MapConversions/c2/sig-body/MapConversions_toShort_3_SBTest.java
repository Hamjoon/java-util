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

        // 1. Converting a String using the mock Converter
        Short fromString = MapConversions.toShort("123", mockConverter);
        assertEquals(Short.valueOf((short) 123), fromString);

        // 2. Converting a Short value directly (no conversion should be performed)
        Short original = Short.valueOf((short) 7);
        Short fromShort = MapConversions.toShort(original, mockConverter);
        assertSame(original, fromShort);

        // 3. Converting a null reference should yield null
        assertNull(MapConversions.toShort(null, mockConverter));

        // 4. Converting a map that contains a Short under the key "value"
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("value", Short.valueOf((short) 42));
        Short fromMap = MapConversions.toShort(map, mockConverter);
        assertEquals(Short.valueOf((short) 42), fromMap);
    }
}
