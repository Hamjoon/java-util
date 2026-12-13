package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toDouble(Object, Converter)}.
 */
public class MapConversions_toDouble_7_SBTest {

    @Test
    public void testToDouble() {
        // 1. Null source should produce null.
        assertNull("null source must return null", MapConversions.toDouble(null, null));

        // 2. Direct Double instance should be returned unchanged.
        Double sourceDouble = 5.5;
        assertEquals("same Double instance should be returned", sourceDouble,
                MapConversions.toDouble(sourceDouble, null));

        // 3. Numeric String should be parsed to Double.
        assertEquals("numeric String should be parsed", Double.valueOf(12.34),
                MapConversions.toDouble("12.34", null));

        // 4. Non‑numeric String should result in null.
        assertNull("non‑numeric String must return null", MapConversions.toDouble("abc", null));

        // 5. Map containing a recognised value key ("value") with a numeric String.
        Map<String, Object> map = new HashMap<>();
        map.put("value", "99.9");
        assertEquals("Map with key 'value' containing numeric String should be converted",
                Double.valueOf(99.9), MapConversions.toDouble(map, null));

        // 6. Map containing a recognised value key ("value") with a Double.
        map.clear();
        map.put("value", 123.45);
        assertEquals("Map with key 'value' containing Double should be returned",
                Double.valueOf(123.45), MapConversions.toDouble(map, null));
    }
}
