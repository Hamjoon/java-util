package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toBoolean(Object, Converter)}.
 */
public class MapConversions_toBoolean_8_SBTest {

    @Test
    public void testToBoolean() {
        // --------------------------------------------------------------------
        // 1. Direct Boolean values – should be returned unchanged.
        // --------------------------------------------------------------------
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(Boolean.TRUE, null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(Boolean.FALSE, null));

        // --------------------------------------------------------------------
        // 2. String values – case‑insensitive parsing.
        // --------------------------------------------------------------------
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("true", null));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("TrUe", null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("false", null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("FaLsE", null));

        // --------------------------------------------------------------------
        // 3. Numeric values – zero is false, any other number is true.
        // --------------------------------------------------------------------
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(Integer.valueOf(0), null));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(Integer.valueOf(1), null));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(Long.valueOf(-42L), null));

        // --------------------------------------------------------------------
        // 4. Null input – should return null (no conversion possible).
        // --------------------------------------------------------------------
        assertNull(MapConversions.toBoolean(null, null));

        // --------------------------------------------------------------------
        // 5. Map input – the method looks for a value under a set of known keys.
        //    We mock a Converter so that the value extracted from the map is
        //    converted to Boolean by the mock rather than by internal logic.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock simply delegates to Boolean.valueOf for String arguments.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Boolean.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return (arg instanceof String) ? Boolean.valueOf((String) arg) : null;
               });

        // Map with the primary key "value"
        Map<String, Object> map1 = new HashMap<>();
        map1.put("value", "true");
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(map1, mockConverter));

        // Map with an alternative key "bool"
        Map<String, Object> map2 = new HashMap<>();
        map2.put("bool", "false");
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(map2, mockConverter));

        // Map with a numeric value – the mock will return null, so the
        // conversion should fall back to the default numeric handling.
        Map<String, Object> map3 = new HashMap<>();
        map3.put("value", Integer.valueOf(0));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(map3, mockConverter));

        // Map with an unknown key – conversion should yield null.
        Map<String, Object> map4 = new HashMap<>();
        map4.put("unknown", "true");
        assertNull(MapConversions.toBoolean(map4, mockConverter));
    }
}
