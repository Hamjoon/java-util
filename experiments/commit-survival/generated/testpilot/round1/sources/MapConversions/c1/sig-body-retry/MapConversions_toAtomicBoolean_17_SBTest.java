package com.cedarsoftware.util.convert;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toAtomicBoolean_17_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Boolean true should become AtomicBoolean true
        Map<String, Object> mapTrue = new HashMap<>();
        mapTrue.put("value", Boolean.TRUE);
        AtomicBoolean abTrue = MapConversions.toAtomicBoolean(mapTrue, null);
        assertNotNull("Conversion of Boolean.TRUE returned null", abTrue);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", abTrue.get());

        // String "false" should become AtomicBoolean false
        Map<String, Object> mapFalseStr = new HashMap<>();
        mapFalseStr.put("value", "false");
        AtomicBoolean abFalseStr = MapConversions.toAtomicBoolean(mapFalseStr, null);
        assertNotNull("Conversion of \"false\" returned null", abFalseStr);
        assertFalse("AtomicBoolean should be false for string \"false\"", abFalseStr.get());

        // Integer 0 should become AtomicBoolean false
        Map<String, Object> mapZero = new HashMap<>();
        mapZero.put("value", Integer.valueOf(0));
        AtomicBoolean abZero = MapConversions.toAtomicBoolean(mapZero, null);
        assertNotNull("Conversion of Integer 0 returned null", abZero);
        assertFalse("AtomicBoolean should be false for Integer 0", abZero.get());

        // Null input should return null (no conversion possible)
        AtomicBoolean abNull = MapConversions.toAtomicBoolean(null, null);
        assertNull("Conversion of null should return null", abNull);
    }
}
