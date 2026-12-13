package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

public class MapConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // Create a mock Converter – it will only be used for types that MapConversions cannot handle directly.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Direct numeric conversion (Integer → Short) via a map entry
        Map<String, Object> map1 = new HashMap<>();
        map1.put("value", 10);
        assertEquals(Short.valueOf((short) 10), MapConversions.toShort(map1, "value", converter));

        // 2. String numeric conversion ("20" → Short) via a map entry
        Map<String, Object> map2 = new HashMap<>();
        map2.put("value", "20");
        assertEquals(Short.valueOf((short) 20), MapConversions.toShort(map2, "value", converter));

        // 3. Null map should yield null (no conversion attempted)
        assertNull(MapConversions.toShort(null, "anyKey", converter));

        // 4. Delegation to the supplied Converter for an unsupported type
        Object custom = new Object();
        Map<String, Object> map3 = new HashMap<>();
        map3.put("customKey", custom);
        Mockito.when(converter.convert(custom, Short.class)).thenReturn(Short.valueOf((short) 30));

        Short result = MapConversions.toShort(map3, "customKey", converter);
        assertEquals(Short.valueOf((short) 30), result);

        // Verify that the mock Converter was indeed invoked for the custom object.
        Mockito.verify(converter).convert(custom, Short.class);
    }
}
